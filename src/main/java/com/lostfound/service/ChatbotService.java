package com.lostfound.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Free AI chatbot (rule-based keyword intents).
 * Later you can plug a free LLM API in here.
 */
@Service
public class ChatbotService {

    private final Map<String[], String> intents = new LinkedHashMap<>();

    public ChatbotService() {
        intents.put(new String[]{"team", "developer", "developers", "creator", "creators", "members", "authors"},
                "This website is a group project built by Sudarshan, Gayatri Mahashetty, Atulkrishna Kiran, Bhoomika Panchal and Bhavani Toran. 🎓");
        intents.put(new String[]{"hello", "hi", "hey"},
                "Hello! 👋 I'm the Lost & Found assistant. You can ask me about reporting a lost item, reporting a found item, or searching.");
        intents.put(new String[]{"lost", "missing", "misplaced", "lose"},
                "If you lost something: go to the 'Report Lost' page and enter the item name, color, location and a photo. The AI will automatically look for matching found items.");
        intents.put(new String[]{"found", "find", "picked"},
                "If you found something: go to the 'Report Found' page and add the details and a photo. As soon as the owner is matched, you can get in touch.");
        intents.put(new String[]{"search", "look", "browse"},
                "Use the search bar on the Browse Items page to look up an item by name, color or location. You can also filter by LOST/FOUND and by category.");
        intents.put(new String[]{"match", "ai", "how", "work"},
                "AI matching compares the item name, description, category, color, location and date and gives a match score from 0 to 100. A score of 60 or more is a strong match.");
        intents.put(new String[]{"claim", "return", "mine", "owner"},
                "The uploader's contact details are on the item page. Contact them and show proof (a photo, a bill, a unique mark) to claim your item.");
        intents.put(new String[]{"login", "register", "signup", "account", "password"},
                "You need a free account to submit reports. Use the Register button in the top menu, or Login if you already have an account.");
        intents.put(new String[]{"photo", "image", "picture", "pic"},
                "Uploading a photo is optional but recommended, since a clear photo makes an item easy to recognise. JPG/PNG/WEBP/GIF, max 5MB.");
        intents.put(new String[]{"free", "price", "cost", "charge", "pay"},
                "This website is completely free. 🙂");
        intents.put(new String[]{"safe", "privacy", "security", "scam"},
                "Safety tip: meet in a public place, ask about a unique detail of the item (like a scratch or sticker), and never send money in advance.");
        intents.put(new String[]{"thanks", "thank"},
                "You're welcome! Let me know if you need anything else. 😊");
    }

    public String reply(String message) {
        if (message == null || message.isBlank()) {
            return "Please type something and I'll try to help!";
        }
        String text = " " + message.toLowerCase().replaceAll("[^a-z0-9 ]", " ") + " ";
        for (Map.Entry<String[], String> e : intents.entrySet()) {
            for (String keyword : e.getKey()) {
                if (text.contains(" " + keyword + " ")) {
                    return e.getValue();
                }
            }
        }
        return "Sorry, I didn't understand that. You can ask me about 'lost', 'found', 'search', 'match', 'claim' or 'login'.";
    }
}
