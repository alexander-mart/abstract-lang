(ns nlg.cli
  (:require [clojure.edn :as edn]
            [nlg.core :as core]
            [nlg.discourse :as discourse]
            [nlg.planner :as planner]))

(defn abstract-plan? [data]
  (and (vector? data)
       (vector? (first data))
       (keyword? (ffirst data))))

(defn -main [& [input-path lex-path ent-path]]
  (let [lexicon  (edn/read-string (slurp (or lex-path "data/lexicon.edn")))
        entities (edn/read-string (slurp (or ent-path "data/entities.edn")))
        raw-data (edn/read-string (slurp (or input-path "data/abstract-plan.edn")))
        trees    (if (abstract-plan? raw-data)
                   (planner/plan-story entities raw-data)
                   raw-data)]
    (doseq [lang [:ru :fr :tp]]
      (let [out (if (vector? trees)
                  (discourse/render-paragraph lexicon trees lang)
                  (core/render-sentence lexicon trees lang))]
        (println (str (name lang) " => " out))))))
