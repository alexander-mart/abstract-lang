#!/usr/bin/env babashka
(require '[clojure.string :as str])

;; 1. Мини-лексикон (в проде это заменяется Datalog-запросом к Datalevin)
(def lexicon
  {:lex/if      {:ru {:lemma "если"}
                 :fr {:lemma "si"}
                 :tp {:lemma ""}} ;; В Toki Pona условие ставится через частицу "la" в конце клаузы
   :lex/db      {:ru {:gender :fem  :forms {:sing {:nom "база данных" :acc "базу данных"}}}
                 :fr {:gender :fem  :forms {:sing "base de données"}}
                 :tp {:lemma "poki-sona[:svc/db]"}}
   :lex/fail    {:ru {:forms {:past {:masc "упал" :fem "упала" :plur "упали"}}}
                 :fr {:aux :etre :participle {:masc "tombé" :fem "tombée" :plur-fem "tombées"}}
                 :tp {:lemma "pakala"}}
   :lex/proxy   {:ru {:gender :masc :forms {:sing {:nom "прокси-сервер" :acc "прокси-сервер"}}}
                 :fr {:gender :masc :forms {:sing "serveur proxy"}}
                 :tp {:lemma "ilo[:svc/proxy]"}}
   :lex/must    {:ru {:forms {:pres {:masc "должен" :fem "должна" :plur "должны"}}}
                 :fr {:forms {:pres {:sing "doit" :plur "doivent"}}}
                 :tp {:lemma "o"}}
   :lex/block   {:ru {:forms {:inf "блокировать"}}
                 :fr {:forms {:inf "bloquer"}}
                 :tp {:lemma "pini"}}
   :lex/request {:ru {:gender :masc :forms {:plur {:nom "запросы" :acc "запросы"}}}
                 :fr {:gender :fem  :forms {:plur "requêtes"}}
                 :tp {:lemma "toki[:user/request]"}}})

;; 2. Вспомогательные функции морфологии
(defn fr-article [def? gender number]
  (when (= def? :def)
    (cond
      (= number :plur) "les "
      (= gender :fem)  "la "
      :else            "le ")))

(defn realize-noun [node lang case-role]
  (let [entry  (get-in lexicon [(:lex node) lang])
        number (get-in node [:feats :number] :sing)
        def?   (get-in node [:feats :def] :indef)
        gender (:gender entry)]
    (case lang
      :ru (get-in entry [:forms number case-role])
      :fr (str (fr-article def? gender number) (get-in entry [:forms number]))
      :tp (:lemma entry))))

(defn realize-verb [node lang subj-info]
  (let [entry  (get-in lexicon [(:lex node) lang])
        tense  (get-in node [:feats :tense])
        form   (get-in node [:feats :form])
        gender (:gender subj-info :masc)
        number (:number subj-info :sing)
        agr-key (if (= number :plur) :plur gender)]
    (case lang
      :ru (if (= form :inf)
            (get-in entry [:forms :inf])
            (get-in entry [:forms tense agr-key]))
      :fr (cond
            (= form :inf) (get-in entry [:forms :inf])
            (= tense :past)
            (let [aux  (if (= number :plur) "sont" "est")
                  part (get-in entry [:participle (if (and (= number :plur) (= gender :fem)) :plur-fem agr-key)])]
              (str aux " " part))
            :else (get-in entry [:forms tense number]))
      :tp (:lemma entry))))

;; 3. Рекурсивная линеаризация UD-дерева
(declare linearize)

(defn extract-subj-info [deps lang]
  (if-let [subj (first (filter #(= (:rel %) :nsubj) deps))]
    {:gender (get-in lexicon [(:lex subj) lang :gender] :masc)
     :number (get-in subj [:feats :number] :sing)}
    {:gender :masc :number :sing}))

(defn linearize [node lang & {:keys [case-role] :or {case-role :nom}}]
  (let [pos       (:pos node)
        deps      (:deps node [])
        by-rel    (group-by :rel deps)
        subj-info (extract-subj-info deps lang)]
    (case pos
      :sconj (get-in lexicon [(:lex node) lang :lemma])
      :noun  (realize-noun node lang case-role)
      :verb
      (let [mark-str  (some-> (:mark by-rel) first (linearize lang))
            advcl-str (some-> (:advcl by-rel) first (linearize lang))
            subj-str  (some-> (:nsubj by-rel) first (linearize lang :case-role :nom))
            verb-str  (realize-verb node lang subj-info)
            xcomp-str (some-> (:xcomp by-rel) first (linearize lang))
            obj-str   (some-> (:obj by-rel) first (linearize lang :case-role :acc))]
        (case lang
          ;; Русский и Французский: [Придаточное], [Союз] [Подлежащее] [Глагол] [Инфинитив] [Дополнение]
          (:ru :fr)
          (let [clause (->> [mark-str subj-str verb-str xcomp-str obj-str]
                            (remove str/blank?)
                            (str/join " "))]
            (if advcl-str
              (str advcl-str ", " clause)
              clause))

          ;; Toki Pona IR: [Подлежащее] li [Глагол] e [Дополнение] + "la," для придаточного
          :tp
          (let [pred   (if (= (:rel node) :xcomp)
                         verb-str
                         (str (when-not (= verb-str "o") "li ") verb-str))
                obj-tp (when obj-str (str "e " obj-str))
                clause (->> [subj-str pred xcomp-str obj-tp]
                            (remove str/blank?)
                            (str/join " "))]
            (cond
              (= (:rel node) :advcl) (str clause " la,")
              advcl-str              (str advcl-str " " clause)
              :else                  clause)))))))

;; 4. Форматирование и запуск на 3 языках
(require '[clojure.edn :as edn])

(def tree-path (or (first *command-line-args*) "sample-ud-tree.edn"))
(def ud-tree   (edn/read-string (slurp tree-path)))

(defn render-sentence [tree lang]
  (let [raw (linearize tree lang)]
    (str (-> (subs raw 0 1) str/upper-case) (subs raw 1) ".")))

(doseq [lang [:ru :fr :tp]]
  (println (str (name lang) " => " (render-sentence ud-tree lang))))
