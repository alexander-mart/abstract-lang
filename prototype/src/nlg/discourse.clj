(ns nlg.discourse
  (:require [clojure.string :as str]
            [nlg.core :as core]))

(defn rewrite-node
  [lexicon node lang seen]
  (let [entity (:entity node)]
    (if (and (= (:pos node) :noun) entity (contains? @seen entity))
      (let [number (get-in node [:feats :number] :sing)
            gender (get-in lexicon [(:lex node) lang :gender] :masc)]
        {:rel   (:rel node)
         :pos   :noun
         :lex   (if (= number :plur) :lex/pron-3pl :lex/pron-3sg)
         :feats (assoc (:feats node)
                       :pron?  true
                       :gender gender
                       :number number)})
      (do
        (when (and (= (:pos node) :noun) entity)
          (swap! seen conj entity))
        (if (:deps node)
          (update node :deps (fn [ds] (mapv #(rewrite-node lexicon % lang seen) ds)))
          node)))))

(defn render-paragraph
  [lexicon trees lang]
  (let [seen (atom #{})]
    (->> trees
         (map (fn [tree]
                (let [contextual-tree (rewrite-node lexicon tree lang seen)]
                  (core/render-sentence lexicon contextual-tree lang))))
         (str/join " "))))
