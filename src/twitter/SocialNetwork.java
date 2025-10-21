package twitter;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SocialNetwork {

    /**
     * Guess who might follow whom, from evidence found in tweets.
     *
     * One kind of evidence: if Ernie @-mentions Bert in a tweet,
     * then Ernie might follow Bert.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> followsGraph = new HashMap<>();

        // Regex to extract @mentions in tweets (case-insensitive)
        Pattern mentionPattern = Pattern.compile("@([a-zA-Z0-9_]+)");

        for (Tweet tweet : tweets) {
            String author = tweet.getAuthor().toLowerCase();
            String text = tweet.getText();

            // Find all mentions in the tweet
            Matcher matcher = mentionPattern.matcher(text);
            Set<String> mentions = new HashSet<>();

            while (matcher.find()) {
                String mentionedUser = matcher.group(1).toLowerCase();
                // A user cannot follow themselves
                if (!mentionedUser.equals(author)) {
                    mentions.add(mentionedUser);
                }
            }

            // If author already in graph, add to their following list
            if (!mentions.isEmpty()) {
                followsGraph.putIfAbsent(author, new HashSet<>());
                followsGraph.get(author).addAll(mentions);
            }
        }

        return followsGraph;
    }

    /**
     * Find the people who have the most influence (most followers)
     * in the given followsGraph.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        Map<String, Integer> followersCount = new HashMap<>();
        Set<String> allUsers = new HashSet<>();

        // Collect all users (both as followers and followed)
        allUsers.addAll(followsGraph.keySet());
        for (Map.Entry<String, Set<String>> e : followsGraph.entrySet()) {
            String follower = e.getKey().toLowerCase();
            allUsers.add(follower);

            for (String followed : e.getValue()) {
                String user = followed.toLowerCase();
                allUsers.add(user);
                followersCount.put(user, followersCount.getOrDefault(user, 0) + 1);
            }
        }

        // Ensure every user appears in followersCount (even with 0 followers)
        for (String u : allUsers) {
            followersCount.putIfAbsent(u, 0);
        }

        // Sort users by follower count (descending)
        List<String> users = new ArrayList<>(allUsers);
        users.sort(Comparator.comparingInt((String u) -> followersCount.get(u)).reversed());

        return users;
    }
}
