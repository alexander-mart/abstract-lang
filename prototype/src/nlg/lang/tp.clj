(ns nlg.lang.tp
  (:require [clojure.string :as str]))

(defn realize-noun [entry _node _case-role]
  (:lemma entry))

(defn realize-verb [entry _node _subj-info]
  (:lemma entry))

(defn assemble-clause [node {:keys [advcl subj verb xcomp obj]}]
  (let [pred   (if (= (:rel node) :xcomp)
                 verb
                 (str (when-not (= verb "o") "li ") verb))
        obj-tp (when obj (str "e " obj))
        clause (->> [subj pred xcomp obj-tp]
                    (remove str/blank?)
                    (str/join " "))]
    (cond
      (= (:rel node) :advcl) (str clause " la,")
      advcl                  (str advcl " " clause)
      :else                  clause)))
