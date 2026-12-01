package me.joshmckinney.inventory.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryModelTest {

    @BeforeEach
    void resetInventory() {
        Inventory.getAllParts().clear();
        Inventory.getAllProducts().clear();
        Inventory.getLookupPart().clear();
        Inventory.getLookupProduct().clear();
    }

    @Test
    void inHouseAndOutsourcedPartsExposeExpectedProperties() {
        InHouse dough = new InHouse(1, "Dough", 3.00, 50, 10, 100, 42);
        Outsourced pepperoni = new Outsourced(2, "Pepperoni", 1.25, 35, 20, 40, "Meat Co");

        assertEquals(1, dough.getId());
        assertEquals("Dough", dough.getName());
        assertEquals(3.00, dough.getPrice());
        assertEquals(50, dough.getStock());
        assertEquals(10, dough.getMin());
        assertEquals(100, dough.getMax());
        assertEquals(42, dough.getMachineId());

        assertEquals(2, pepperoni.getId());
        assertEquals("Pepperoni", pepperoni.getName());
        assertEquals("Meat Co", pepperoni.getCompanyName());
    }

    @Test
    void lookupPartByIdFindsNonFirstItemAndReturnsNullWhenMissing() {
        InHouse first = new InHouse(1, "Dough", 3.00, 50, 10, 100, 1);
        Outsourced second = new Outsourced(2, "Pepperoni", 1.25, 35, 20, 40, "Meat Co");
        Inventory.addPart(first);
        Inventory.addPart(second);

        Part found = Inventory.lookupPart(2);
        assertSame(second, found);
        assertNull(Inventory.lookupPart(999));
    }

    @Test
    void lookupPartByNameIsCaseInsensitiveAndMatchesSubstrings() {
        Inventory.addPart(new InHouse(1, "Tomato Sauce", 2.00, 41, 25, 100, 2));
        Inventory.addPart(new InHouse(2, "Buffalo Sauce", 1.00, 37, 10, 40, 3));
        Inventory.addPart(new InHouse(3, "Cheese", 1.25, 75, 50, 150, 4));

        var matches = Inventory.lookupPart("sauce");
        assertEquals(2, matches.size());
    }

    @Test
    void updateAndDeletePartModifyInventoryState() {
        InHouse original = new InHouse(1, "Dough", 3.00, 50, 10, 100, 1);
        Inventory.addPart(original);

        Outsourced updated = new Outsourced(1, "Artisan Dough", 4.50, 40, 10, 100, "Bakery Co");
        Inventory.updatePart(0, updated);

        assertSame(updated, Inventory.lookupPart(1));
        assertTrue(Inventory.deletePart(updated));
        assertFalse(Inventory.deletePart(updated));
        assertTrue(Inventory.getAllParts().isEmpty());
    }

    @Test
    void productManagesAssociatedPartsAndLookupByIdWorks() {
        InHouse dough = new InHouse(1, "Dough", 3.00, 50, 10, 100, 1);
        InHouse cheese = new InHouse(2, "Cheese", 1.25, 75, 50, 150, 4);

        Product bread = new Product(1, "Garlic Bread", 15, 6.99, 10, 25);
        Product pizza = new Product(2, "Cheese Pizza", 9, 13.99, 1, 10);
        pizza.addAssociatedPart(dough);
        pizza.addAssociatedPart(cheese);

        Inventory.addProduct(bread);
        Inventory.addProduct(pizza);

        Product found = Inventory.lookupProduct(2);
        assertNotNull(found);
        assertEquals("Cheese Pizza", found.getName());
        assertEquals(2, found.getAllAssociatedParts().size());

        assertTrue(found.deleteAssociatedPart(dough));
        assertFalse(found.deleteAssociatedPart(dough));
        assertEquals(1, found.getAllAssociatedParts().size());
        assertEquals(1, Inventory.lookupProduct("pizza").size());
        assertNull(Inventory.lookupProduct(404));
        assertTrue(Inventory.deleteProduct(bread));
        assertFalse(Inventory.deleteProduct(bread));
    }
}
