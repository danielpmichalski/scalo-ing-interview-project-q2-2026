package com.example.notifier.service;

import com.example.notifier.domain.PriceSignal;
import com.example.notifier.domain.Rule;
import com.example.notifier.domain.RuleOperator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleEvaluatorTest {

  private final RuleEvaluator evaluator = new RuleEvaluator();

  private Rule rule(RuleOperator op, String operand) {
    return Rule.builder().id("r").operator(op).operand(operand).build();
  }

  private PriceSignal signal(String itemType, String price) {
    return new PriceSignal(itemType, new BigDecimal(price));
  }

  // ------------------------------------------------------------------
  // ITEM_IS
  // ------------------------------------------------------------------

  @Test
  void itemIs_matchesExact() {
    assertTrue(evaluator.evaluate(rule(RuleOperator.ITEM_IS, "gold"), signal("gold", "1000")));
  }

  @Test
  void itemIs_matchesCaseInsensitive() {
    assertTrue(evaluator.evaluate(rule(RuleOperator.ITEM_IS, "GOLD"), signal("gold", "1000")));
  }

  @Test
  void itemIs_doesNotMatchDifferentItem() {
    assertFalse(evaluator.evaluate(rule(RuleOperator.ITEM_IS, "silver"), signal("gold", "1000")));
  }

  // ------------------------------------------------------------------
  // ITEM_IS_NOT
  // ------------------------------------------------------------------

  @Test
  void itemIsNot_matchesWhenItemDiffers() {
    assertTrue(evaluator.evaluate(rule(RuleOperator.ITEM_IS_NOT, "silver"), signal("gold", "1000")));
  }

  @Test
  void itemIsNot_doesNotMatchSameItem() {
    assertFalse(evaluator.evaluate(rule(RuleOperator.ITEM_IS_NOT, "gold"), signal("gold", "1000")));
  }

  @Test
  void itemIsNot_caseInsensitive() {
    assertFalse(evaluator.evaluate(rule(RuleOperator.ITEM_IS_NOT, "GOLD"), signal("gold", "1000")));
  }

  // ------------------------------------------------------------------
  // PRICE_EQUAL
  // ------------------------------------------------------------------

  @Test
  void priceEqual_matchesExact() {
    assertTrue(evaluator.evaluate(rule(RuleOperator.PRICE_EQUAL, "2000.00"), signal("gold", "2000.00")));
  }

  @Test
  void priceEqual_matchesDifferentScale() {
    // compareTo("2000") == compareTo("2000.00") — scale is irrelevant
    assertTrue(evaluator.evaluate(rule(RuleOperator.PRICE_EQUAL, "2000"), signal("gold", "2000.00")));
  }

  @Test
  void priceEqual_doesNotMatchDifferentPrice() {
    assertFalse(evaluator.evaluate(rule(RuleOperator.PRICE_EQUAL, "1999.99"), signal("gold", "2000.00")));
  }

  // ------------------------------------------------------------------
  // PRICE_GTE  (price >= operand)
  // ------------------------------------------------------------------

  @ParameterizedTest(name = "price {0} >= {1}  →  {2}")
  @CsvSource({
    "2000.00, 2000.00, true",   // equal boundary
    "2000.01, 2000.00, true",   // above
    "1999.99, 2000.00, false",  // below
  })
  void priceGte(String price, String operand, boolean expected) {
    assertEquals(expected,
      evaluator.evaluate(rule(RuleOperator.PRICE_GTE, operand), signal("gold", price)));
  }

  // ------------------------------------------------------------------
  // PRICE_GT  (price > operand)
  // ------------------------------------------------------------------

  @ParameterizedTest(name = "price {0} > {1}  →  {2}")
  @CsvSource({
    "2000.01, 2000.00, true",   // above
    "2000.00, 2000.00, false",  // equal — not strictly greater
    "1999.99, 2000.00, false",  // below
  })
  void priceGt(String price, String operand, boolean expected) {
    assertEquals(expected,
      evaluator.evaluate(rule(RuleOperator.PRICE_GT, operand), signal("gold", price)));
  }

  // ------------------------------------------------------------------
  // PRICE_LTE  (price <= operand)
  // ------------------------------------------------------------------

  @ParameterizedTest(name = "price {0} <= {1}  →  {2}")
  @CsvSource({
    "2000.00, 2000.00, true",   // equal boundary
    "1999.99, 2000.00, true",   // below
    "2000.01, 2000.00, false",  // above
  })
  void priceLte(String price, String operand, boolean expected) {
    assertEquals(expected,
      evaluator.evaluate(rule(RuleOperator.PRICE_LTE, operand), signal("gold", price)));
  }

  // ------------------------------------------------------------------
  // PRICE_LT  (price < operand)
  // ------------------------------------------------------------------

  @ParameterizedTest(name = "price {0} < {1}  →  {2}")
  @CsvSource({
    "1999.99, 2000.00, true",   // below
    "2000.00, 2000.00, false",  // equal — not strictly less
    "2000.01, 2000.00, false",  // above
  })
  void priceLt(String price, String operand, boolean expected) {
    assertEquals(expected,
      evaluator.evaluate(rule(RuleOperator.PRICE_LT, operand), signal("gold", price)));
  }
}
