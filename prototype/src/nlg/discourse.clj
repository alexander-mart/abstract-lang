(ns nlg.discourse
  (:require [clojure.string :as str]
            [nlg.core :as core]))

(defn unambiguous?
  "Проверяет, является ли entity единственной известной сущностью с таким же родом и числом."
  [seen-map entity gender number]
  (let [same-bucket (filter (fn [[_ v]]
                              (and (= (:gender v) gender)
                                   (= (:number v) number)))
                            seen-map)]
    (and (= (count same-bucket) 1)
         (= (ffirst same-bucket) entity))))

(defn rewrite-node
  [lexicon node lang seen]
  (let [entity (:entity node)]
    (if (= (:pos node) :noun)
      (let [number (get-in node [:feats :number] :sing)
            gender (get-in lexicon [(:lex node) lang :gender] :masc)]
        (if (and entity (unambiguous? @seen entity gender number))
          {:rel   (:rel node)
           :pos   :noun
           :lex   (if (= number :plur) :lex/pron-3pl :lex/pron-3sg)
           :feats (assoc (:feats node)
                         :pron?  true
                         :gender gender
                         :number number)}
          (do
            (when entity
              (swap! seen assoc entity {:gender gender :number number}))
            node)))
      (if (:deps node)
        (update node :deps (fn [ds] (mapv #(rewrite-node lexicon % lang seen) ds)))
        node))))

(defn render-paragraph
  [lexicon trees lang]
  (let [seen (atom {})]
    (->> trees
         (map (fn [tree]
                (let [contextual-tree (rewrite-node lexicon tree lang seen)]
                  (core/render-sentence lexicon contextual-tree lang))))
         (str/join " "))))
