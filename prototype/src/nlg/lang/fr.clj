(ns nlg.lang.fr
  (:require [clojure.string :as str]))

(defn article [def? gender number]
  (when (= def? :def)
    (cond
      (= number :plur) "les "
      (= gender :fem)  "la "
      :else            "le ")))

(defn realize-noun [entry node _case-role]
  (let [number (get-in node [:feats :number] :sing)
        def?   (get-in node [:feats :def] :indef)
        gender (:gender entry)]
    (str (article def? gender number) (get-in entry [:forms number]))))

(defn realize-verb [entry node subj-info]
  (let [tense   (get-in node [:feats :tense])
        form    (get-in node [:feats :form])
        gender  (:gender subj-info :masc)
        number  (:number subj-info :sing)
        agr-key (if (= number :plur) :plur gender)]
    (cond
      (= form :inf) (get-in entry [:forms :inf])
      (= tense :past)
      (let [aux  (if (= number :plur) "sont" "est")
            part (get-in entry [:participle (if (and (= number :plur) (= gender :fem)) :plur-fem agr-key)])]
        (str aux " " part))
      :else (get-in entry [:forms tense number]))))

(defn assemble-clause [_node {:keys [mark advcl subj verb xcomp obj]}]
  (let [clause (->> [mark subj verb xcomp obj]
                    (remove str/blank?)
                    (str/join " "))]
    (if advcl (str advcl ", " clause) clause)))
