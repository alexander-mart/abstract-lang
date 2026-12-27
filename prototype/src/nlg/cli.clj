(ns nlg.cli
  (:require [clojure.edn :as edn]
            [nlg.core :as core]
            [nlg.discourse :as discourse]))

(defn -main [& [input-path lex-path]]
  (let [lexicon (edn/read-string (slurp (or lex-path "data/lexicon.edn")))
        data    (edn/read-string (slurp (or input-path "data/sample-discourse.edn")))]
    (doseq [lang [:ru :fr :tp]]
      (let [out (if (vector? data)
                  (discourse/render-paragraph lexicon data lang)
                  (core/render-sentence lexicon data lang))]
        (println (str (name lang) " => " out))))))
