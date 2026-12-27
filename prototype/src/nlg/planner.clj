(ns nlg.planner)

(defn entity->noun [entities rel ent-id]
  (let [{:keys [lex number]} (get entities ent-id)]
    (when-not lex
      (throw (ex-info "Неизвестная сущность в плане" {:entity ent-id})))
    {:rel    rel
     :entity ent-id
     :lex    lex
     :pos    :noun
     :feats  {:number (or number :sing) :def :def}}))

(defn action->verb [entities verb-kw args tense & {:keys [rel form] :or {rel :root}}]
  (let [lex-kw (keyword "lex" (name verb-kw))
        [subj-id obj-id] args
        deps   (cond-> []
                 subj-id (conj (entity->noun entities :nsubj subj-id))
                 obj-id  (conj (entity->noun entities :obj obj-id)))]
    (cond-> {:rel   rel
             :lex   lex-kw
             :pos   :verb
             :feats (cond-> {}
                      tense (assoc :tense tense)
                      form  (assoc :form form))}
      (seq deps) (assoc :deps deps))))

(declare plan-expr)

(defn plan-expr
  "Рекурсивно разворачивает компактный абстрактный конструктор в UD-дерево."
  [entities expr & {:keys [tense rel] :or {tense :pres rel :root}}]
  (let [[op & args] expr]
    (case op
      ;; Условие: [:cond <причина-в-прошедшем> <следствие>]
      :cond
      (let [[cond-expr main-expr] args
            advcl-tree (-> (plan-expr entities cond-expr :tense :past :rel :advcl)
                           (update :deps (fnil conj []) {:rel :mark :lex :lex/if :pos :sconj}))
            main-tree  (plan-expr entities main-expr :tense tense :rel rel)]
        (update main-tree :deps (fnil conj []) advcl-tree))

      ;; Модальность долженствования: [:must [:scale :svc/proxy :svc/workers]]
      :must
      (let [[inner-expr] args
            [inner-verb subj-id & rest-args] inner-expr
            subj-node  (entity->noun entities :nsubj subj-id)
            xcomp-node (action->verb entities inner-verb (cons nil rest-args) nil :rel :xcomp :form :inf)]
        {:rel   rel
         :lex   :lex/must
         :pos   :verb
         :feats {:tense tense}
         :deps  [subj-node xcomp-node]})

      ;; Маркер будущего времени: [:fut [:restart :svc/balancer :svc/queue]]
      :fut
      (plan-expr entities (first args) :tense :fut :rel rel)

      ;; Базовый предикат действия: [:overflow :svc/queue] или [:scale :svc/proxy :svc/balancer]
      (action->verb entities op args tense :rel rel))))

(defn plan-story
  "Превращает вектор компактных фактов в вектор готовых UD-деревьев."
  [entities abstract-facts]
  (mapv #(plan-expr entities %) abstract-facts))
