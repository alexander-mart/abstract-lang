(ns nlg.core
  (:require [clojure.string :as str]
            [nlg.lang.ru :as ru]
            [nlg.lang.fr :as fr]
            [nlg.lang.tp :as tp]))

(def lang-modules {:ru {:noun ru/realize-noun :verb ru/realize-verb :clause ru/assemble-clause}
                   :fr {:noun fr/realize-noun :verb fr/realize-verb :clause fr/assemble-clause}
                   :tp {:noun tp/realize-noun :verb tp/realize-verb :clause tp/assemble-clause}})

(defn extract-subj-info [lexicon deps lang]
  (if-let [subj (first (filter #(= (:rel %) :nsubj) deps))]
    {:gender (or (get-in subj [:feats :gender])
                 (get-in lexicon [(:lex subj) lang :gender])
                 :masc)
     :number (get-in subj [:feats :number] :sing)}
    {:gender :masc :number :sing}))

(defn linearize [lexicon node lang & {:keys [case-role] :or {case-role :nom}}]
  (let [pos       (:pos node)
        entry     (get-in lexicon [(:lex node) lang])
        deps      (:deps node [])
        by-rel    (group-by :rel deps)
        subj-info (extract-subj-info lexicon deps lang)
        handlers  (get lang-modules lang)
        lin       (fn [rel & args]
                    (when-let [child (first (get by-rel rel))]
                      (apply linearize lexicon child lang args)))]
    (case pos
      :sconj (:lemma entry)
      :noun  ((:noun handlers) entry node case-role)
      :verb  (let [obj-node (first (:obj by-rel))
                   parts    {:mark         (lin :mark)
                             :advcl        (lin :advcl)
                             :subj         (lin :nsubj :case-role :nom)
                             :verb         ((:verb handlers) entry node subj-info)
                             :xcomp        (lin :xcomp)
                             :obj          (lin :obj :case-role :acc)
                             :obj-is-pron? (true? (get-in obj-node [:feats :pron?]))}]
               ((:clause handlers) node parts))
      (throw (ex-info "Неизвестный или пустой :pos в узле" {:node node})))))

(defn render-sentence [lexicon tree lang]
  (let [raw (linearize lexicon tree lang)]
    (if (str/blank? raw) "" (str (-> (subs raw 0 1) str/upper-case) (subs raw 1) "."))))
