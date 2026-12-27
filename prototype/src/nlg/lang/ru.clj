(ns nlg.lang.ru
  (:require [clojure.string :as str]))

(defn realize-noun [entry node case-role]
  (let [number (get-in node [:feats :number] :sing)
        gender (get-in node [:feats :gender] (:gender entry :masc))]
    (if (get-in node [:feats :pron?])
      (get-in entry [:forms gender case-role])
      (get-in entry [:forms number case-role]))))

(defn realize-verb [entry node subj-info]
  (let [tense   (get-in node [:feats :tense])
        form    (get-in node [:feats :form])
        agr-key (if (= (:number subj-info) :plur) :plur (:gender subj-info :masc))]
    (if (= form :inf)
      (get-in entry [:forms :inf])
      (get-in entry [:forms tense agr-key]))))

(defn assemble-clause [_node {:keys [mark advcl subj verb xcomp obj]}]
  (let [clause (->> [mark subj verb xcomp obj]
                    (remove str/blank?)
                    (str/join " "))]
    (if advcl (str advcl ", " clause) clause)))
