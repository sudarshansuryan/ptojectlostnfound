package com.lostfound.service;

import com.lostfound.model.Item;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchingServiceTest {

    private final MatchingService service = new MatchingService(null); // score() does not use the repository

    private static Item item(Item.Type type, String title, String category, String color, String location, LocalDate date) {
        Item i = new Item();
        i.setType(type);
        i.setTitle(title);
        i.setCategory(category);
        i.setColor(color);
        i.setLocation(location);
        i.setEventDate(date);
        return i;
    }

    @Test
    void similarItemsScoreHigh() {
        LocalDate d = LocalDate.of(2026, 11, 20);
        Item lost = item(Item.Type.LOST, "Black leather wallet", "Wallet", "Black", "Central Library Pune", d);
        Item found = item(Item.Type.FOUND, "Black wallet", "Wallet", "black", "Central Library", d.plusDays(1));
        assertTrue(service.score(lost, found).score() >= 60);
    }

    @Test
    void unrelatedItemsScoreLow() {
        Item lost = item(Item.Type.LOST, "Black leather wallet", "Wallet", "Black", "Central Library", LocalDate.of(2026, 11, 20));
        Item found = item(Item.Type.FOUND, "Silver house keys", "Keys", "Silver", "Railway Station", LocalDate.of(2026, 5, 2));
        assertTrue(service.score(lost, found).score() < 25);
    }
}
