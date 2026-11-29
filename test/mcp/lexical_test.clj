(ns mcp.lexical-test
  (:require [clojure.test :refer [are deftest is]]
            [mcp.lexical :as sut]))

(set! *warn-on-reflection* true)

(defn- unit
  "A Search unit with only an id, a name and an optional docstring.

  String -> SearchUnit
  String -> Maybe String -> SearchUnit"
  ([unit-name] (unit unit-name nil))
  ([unit-name doc]
   (cond-> {:id unit-name :name unit-name}
     doc (assoc :doc doc))))

(def ^:private units
  [(unit "shop.orders/order-total" "Sum of price times quantity over all line items of an order.")
   (unit "shop.orders/apply-discount" "Reduce an amount by a percentage discount code.")
   (unit "shop.inventory/restock-product" "Add delivered units of a product back to the warehouse stock.")
   (unit ":db/connection-pool")
   (unit "shop.orders/Customer")
   (unit "shop.orders/cancel" "Cancel an order.\n  Refunds the payment.")])

(defn- ranked-names
  "The names of `units` that `rank` returns for `query`, in order.

  [SearchUnit] -> String -> [String]"
  [units query]
  (mapv :name (sut/rank query units)))

(deftest words-of-the-qualified-name-match
  (is (= ["shop.orders/order-total"] (ranked-names units "total"))))

(deftest words-of-the-docstring-match
  (is (= ["shop.orders/apply-discount"] (ranked-names units "percentage discount"))))

(deftest every-line-of-the-docstring-matches
  (is (= ["shop.orders/cancel"] (ranked-names units "refund"))))

(deftest edn-keys-and-record-names-are-split-into-words
  (is (= [":db/connection-pool"] (ranked-names units "database connection pool")))
  (is (= ["shop.orders/Customer"] (ranked-names units "customer"))))

(deftest units-matching-more-words-rank-higher
  ;; order-total matches `price` and `quantity`, apply-discount only `code`
  (is (= ["shop.orders/order-total" "shop.orders/apply-discount"]
         (ranked-names units "price quantity code"))))

(deftest rare-words-weigh-more-than-common-ones
  ;; `shop` is in three names, `warehouse` in one docstring
  (is (= "shop.inventory/restock-product"
         (first (ranked-names units "shop warehouse")))))

(deftest plural-and-past-tense-match-the-base-word
  (is (= ["shop.inventory/restock-product"] (ranked-names units "deliver unit")))
  (is (= "shop.orders/order-total" (first (ranked-names units "orders with many items")))))

(deftest stop-words-alone-match-nothing
  (is (= [] (ranked-names units "all of the an by")))
  (is (= [] (ranked-names units ""))))

(def ^:private russian-units
  [(unit "shop.orders/order-total"
         "Сумма цены, умноженной на количество, для всех позиций заказа.")
   (unit "shop.orders/apply-discount"
         "Уменьшить сумму на процент скидки, если есть код при заказе.")
   (unit "shop.inventory/restock-product"
         "Добавить поставленные единицы товара обратно на склад.")])

(deftest russian-stop-words-alone-match-nothing
  (is (= [] (ranked-names russian-units "для при если")))
  (is (= [] (ranked-names russian-units "и в во не что он на"))))

(deftest a-russian-stop-word-in-a-description-does-not-add-a-match
  (are [query expected] (= expected (ranked-names russian-units query))
    "для" []
    "при" []
    "если" []
    "склад" ["shop.inventory/restock-product"]
    "склад для" ["shop.inventory/restock-product"]
    "склад при" ["shop.inventory/restock-product"]
    "склад если" ["shop.inventory/restock-product"]
    "склад на" ["shop.inventory/restock-product"]))

(def ^:private cyrillic-script-units
  [(unit "russian/присел" "присел")
   (unit "russian/пересел" "пересел")
   (unit "russian/выдачу" "выдачу")
   (unit "russian/выдача" "выдача")])

(deftest cyrillic-words-stay-whole
  (are [query expected] (= expected (ranked-names cyrillic-script-units query))
    "присел" ["russian/присел"]
    "пересел" ["russian/пересел"]
    "выдачу" ["russian/выдачу"]
    "выдача" ["russian/выдача"]))

(deftest a-cyrillic-word-ending-in-s-or-es-is-not-cut
  ;; Pure Cyrillic was already left whole by the Latin-only `strip-suffix`;
  ;; these guard against a later change that starts cutting it.
  (are [word truncated] (let [script-units [(unit (str "russian/" word) word)]]
                          (and (= [(str "russian/" word)] (ranked-names script-units word))
                               (= [] (ranked-names script-units truncated))))
    "голос" "голо"
    "бизнес" "бизне"))

(deftest suffix-rules-apply-to-latin-words-only
  ;; A mixed Cyrillic/Latin token is not a Latin-script word, so its trailing
  ;; `s` must not be stripped. This is the case that actually exercises the
  ;; guard: the pure-Cyrillic words above end in Cyrillic letters, not ASCII.
  (let [script-units [(unit "russian/бизнесs" "бизнесs")]]
    (is (= ["russian/бизнесs"] (ranked-names script-units "бизнесs")))
    (is (= [] (ranked-names script-units "бизнес")))))
