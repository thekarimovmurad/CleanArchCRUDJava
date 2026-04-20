package com.MyApp.productapi.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductTest {

    @Nested
    @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("valid data → product with ID, timestamps, version=0")
        void validProduct() {
            Product p = Product.create("Laptop", "A laptop",
                    new BigDecimal("999.99"), 10);

            assertNotNull(p.getId(), "ID should be generated");
            assertEquals("Laptop", p.getName());
            assertEquals("A laptop", p.getDescription());
            assertEquals(new BigDecimal("999.99"), p.getPrice());
            assertEquals(10, p.getQuantity());
            assertNotNull(p.getCreatedAt(), "createdAt should be set");
            assertNotNull(p.getUpdatedAt(), "updatedAt should be set");
            assertEquals(0L, p.getVersion());
        }

        @Test
        @DisplayName("blank name → IllegalArgumentException")
        void blankName() {
            assertThrows(IllegalArgumentException.class,
                    () -> Product.create("", "desc", new BigDecimal("10"), 1));
        }

        @Test
        @DisplayName("null name → IllegalArgumentException")
        void nullName() {
            assertThrows(IllegalArgumentException.class,
                    () -> Product.create(null, "desc", new BigDecimal("10"), 1));
        }

        @Test
        @DisplayName("zero price → IllegalArgumentException")
        void zeroPrice() {
            assertThrows(IllegalArgumentException.class,
                    () -> Product.create("X", "desc", BigDecimal.ZERO, 1));
        }

        @Test
        @DisplayName("negative price → IllegalArgumentException")
        void negativePrice() {
            assertThrows(IllegalArgumentException.class,
                    () -> Product.create("X", "desc", new BigDecimal("-5"), 1));
        }

        @Test
        @DisplayName("null price → IllegalArgumentException")
        void nullPrice() {
            assertThrows(IllegalArgumentException.class,
                    () -> Product.create("X", "desc", null, 1));
        }

        @Test
        @DisplayName("negative quantity → IllegalArgumentException")
        void negativeQuantity() {
            assertThrows(IllegalArgumentException.class,
                    () -> Product.create("X", "desc", new BigDecimal("10"), -1));
        }

        @Test
        @DisplayName("zero quantity → allowed")
        void zeroQuantity() {
            Product p = Product.create("X", "desc", new BigDecimal("10"), 0);
            assertEquals(0, p.getQuantity());
        }

        @Test
        @DisplayName("null description → allowed")
        void nullDescription() {
            Product p = Product.create("X", null, new BigDecimal("10"), 1);
            assertEquals("X", p.getName());
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("valid data → all fields updated, updatedAt refreshed")
        void validUpdate() {
            Product p = Product.create("Old", "old desc",
                    new BigDecimal("100"), 5);

            p.update("New", "new desc", new BigDecimal("200"), 10);

            assertEquals("New", p.getName());
            assertEquals("new desc", p.getDescription());
            assertEquals(new BigDecimal("200"), p.getPrice());
            assertEquals(10, p.getQuantity());
        }

        @Test
        @DisplayName("blank name → IllegalArgumentException")
        void blankName() {
            Product p = Product.create("X", "desc", new BigDecimal("10"), 1);
            assertThrows(IllegalArgumentException.class,
                    () -> p.update("", "desc", new BigDecimal("10"), 1));
        }

        @Test
        @DisplayName("negative price → IllegalArgumentException")
        void negativePrice() {
            Product p = Product.create("X", "desc", new BigDecimal("10"), 1);
            assertThrows(IllegalArgumentException.class,
                    () -> p.update("X", "desc", new BigDecimal("-1"), 1));
        }
    }

    @Nested
    @DisplayName("patch()")
    class Patch {

        @Test
        @DisplayName("only price provided → only price changes")
        void patchPriceOnly() {
            Product p = Product.create("Laptop", "desc",
                    new BigDecimal("100"), 5);

            p.patch(null, null, new BigDecimal("200"), null);

            assertEquals("Laptop", p.getName(), "Name should not change");
            assertEquals("desc", p.getDescription(), "Description should not change");
            assertEquals(new BigDecimal("200"), p.getPrice(), "Price should change");
            assertEquals(5, p.getQuantity(), "Quantity should not change");
        }

        @Test
        @DisplayName("only name provided → only name changes")
        void patchNameOnly() {
            Product p = Product.create("Old", "desc",
                    new BigDecimal("100"), 5);

            p.patch("New", null, null, null);

            assertEquals("New", p.getName());
            assertEquals(new BigDecimal("100"), p.getPrice());
        }

        @Test
        @DisplayName("all null → nothing changes")
        void patchAllNull() {
            Product p = Product.create("X", "desc",
                    new BigDecimal("100"), 5);

            p.patch(null, null, null, null);

            assertEquals("X", p.getName());
            assertEquals(new BigDecimal("100"), p.getPrice());
            assertEquals(5, p.getQuantity());
        }

        @Test
        @DisplayName("blank name → IllegalArgumentException")
        void patchBlankName() {
            Product p = Product.create("X", "desc", new BigDecimal("10"), 1);
            assertThrows(IllegalArgumentException.class,
                    () -> p.patch("", null, null, null));
        }

        @Test
        @DisplayName("negative price → IllegalArgumentException")
        void patchNegativePrice() {
            Product p = Product.create("X", "desc", new BigDecimal("10"), 1);
            assertThrows(IllegalArgumentException.class,
                    () -> p.patch(null, null, new BigDecimal("-1"), null));
        }

        @Test
        @DisplayName("negative quantity → IllegalArgumentException")
        void patchNegativeQuantity() {
            Product p = Product.create("X", "desc", new BigDecimal("10"), 1);
            assertThrows(IllegalArgumentException.class,
                    () -> p.patch(null, null, null, -1));
        }
    }
}