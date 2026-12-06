package com.lostfound.service;

import com.lostfound.model.Item;
import com.lostfound.model.MatchResult;
import com.lostfound.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI Matching (free, Java-based).
 * Compares a lost item with found items (and vice versa) using text similarity (Jaccard on keywords)
 * + category + color + location + date closeness. Score 0-100.
 */
@Service
public class MatchingService {

    private static final int MIN_SCORE = 25;
    private static final int MAX_RESULTS = 5;

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "is", "of", "in", "on", "at", "to", "my", "and", "or", "with", "near", "has", "have",
            "was", "i", "it", "this", "that", "for", "from", "by", "lost", "found");

    private final ItemRepository repository;

    public MatchingService(ItemRepository repository) {
        this.repository = repository;
    }

    public List<MatchResult> findMatches(Item source) {
        Item.Type wanted = source.getType() == Item.Type.LOST ? Item.Type.FOUND : Item.Type.LOST;
        return repository.findByTypeAndStatus(wanted, Item.Status.OPEN).stream()
                .map(candidate -> score(source, candidate))
                .filter(r -> r.score() >= MIN_SCORE)
                .sorted(Comparator.comparingInt(MatchResult::score).reversed())
                .limit(MAX_RESULTS)
                .collect(Collectors.toList());
    }

    MatchResult score(Item a, Item b) {
        double total = 0;
        List<String> reasons = new ArrayList<>();

        // 1) Title + description keyword similarity (max 50)
        double textSim = jaccard(tokens(a.getTitle() + " " + nullToEmpty(a.getDescription())),
                tokens(b.getTitle() + " " + nullToEmpty(b.getDescription())));
        double titleSim = jaccard(tokens(a.getTitle()), tokens(b.getTitle()));
        double textScore = Math.min(1.0, textSim * 1.5 + titleSim * 0.5) * 50;
        if (textScore >= 10) reasons.add("name/description match");
        total += textScore;

        // 2) Category (20)
        if (same(a.getCategory(), b.getCategory())) {
            total += 20;
            reasons.add("same category");
        }

        // 3) Color (10)
        if (same(a.getColor(), b.getColor())) {
            total += 10;
            reasons.add("same color");
        }

        // 4) Location (15)
        double locSim = jaccard(tokens(a.getLocation()), tokens(b.getLocation()));
        if (locSim > 0) {
            total += Math.min(1.0, locSim * 1.5) * 15;
            reasons.add("similar location");
        }

        // 5) Date closeness (5)
        if (a.getEventDate() != null && b.getEventDate() != null) {
            long days = Math.abs(ChronoUnit.DAYS.between(a.getEventDate(), b.getEventDate()));
            if (days <= 7) {
                total += 5 * (1 - days / 7.0);
                reasons.add("dates are close");
            }
        }

        int score = (int) Math.min(100, Math.round(total));
        return new MatchResult(b, score, String.join(", ", reasons));
    }

    private static Set<String> tokens(String text) {
        if (text == null) return Set.of();
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(t -> t.length() > 1 && !STOP_WORDS.contains(t))
                .map(MatchingService::stem)
                .collect(Collectors.toSet());
    }

    /** Very simple stemming: "keys" == "key", "wallets" == "wallet". */
    private static String stem(String t) {
        if (t.length() > 3 && t.endsWith("s")) return t.substring(0, t.length() - 1);
        return t;
    }

    private static double jaccard(Set<String> x, Set<String> y) {
        if (x.isEmpty() || y.isEmpty()) return 0;
        Set<String> inter = new HashSet<>(x);
        inter.retainAll(y);
        Set<String> union = new HashSet<>(x);
        union.addAll(y);
        return (double) inter.size() / union.size();
    }

    private static boolean same(String a, String b) {
        return a != null && b != null && !a.isBlank() && a.trim().equalsIgnoreCase(b.trim());
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
