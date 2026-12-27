(ns nlg.cli
  (:require [clojure.edn :as edn]
            [nlg.core :as core]))

(defn -main [& [tree-path lex-path]]
  (let [lexicon (edn/read-string (slurp (or lex-path "data/lexicon.edn")))
        ud-tree (edn/read-string (slurp (or tree-path "data/sample-ud-tree.edn")))]
    (doseq [lang [:ru :fr :tp]]
      (println (str (name lang) " => " (core/render-sentence lexicon ud-tree lang))))))
