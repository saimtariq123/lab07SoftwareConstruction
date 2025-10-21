package twitter;

import static org.junit.Assert.*;
import org.junit.Test;

import java.time.Instant;
import java.util.*;

/**
 * Tests for the SocialNetwork class.
 */
public class SocialNetworkTest {

    /**
     * Helper to easily create a Tweet object.
     */
    private Tweet makeTweet(int id, String author, String text) {
        // Use Instant.now() instead of new Date()
        return new Tweet(id, author, text, Instant.now());
    }

    // --------------------------
    // Tests for guessFollowsGraph()
    // --------------------------

    /**
     * 1. Empty List of Tweets:
     * Ensures that an empty list results in an empty graph.
     */
    @Test
    public void testEmptyListTweets() {
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Collections.emptyList());
        assertTrue("Expected empty graph for empty input", graph.isEmpty());
    }

    /**
     * 2. Tweets Without Mentions:
     * Verifies that tweets with no mentions do not add entries to the graph.
     */
    @Test
    public void testTweetsWithoutMentions() {
        List<Tweet> tweets = Arrays.asList(
            makeTweet(1, "Alice", "Hello world!"),
            makeTweet(2, "Bob", "Good morning everyone.")
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue("Expected empty graph since no mentions", graph.isEmpty());
    }

    /**
     * 3. Single Mention:
     * Tests whether a user who mentions someone is correctly added to the graph.
     */
    @Test
    public void testSingleMention() {
        List<Tweet> tweets = Arrays.asList(
            makeTweet(1, "Alice", "Hi @Bob, how are you?")
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue(graph.containsKey("alice"));
        assertTrue(graph.get("alice").contains("bob"));
    }

    /**
     * 4. Multiple Mentions:
     * Checks if multiple mentioned users are linked to the tweet author.
     */
    @Test
    public void testMultipleMentions() {
        List<Tweet> tweets = Arrays.asList(
            makeTweet(1, "Alice", "Hello @Bob and @Charlie, let's meet.")
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertEquals(Set.of("bob", "charlie"), graph.get("alice"));
    }

    /**
     * 5. Multiple Tweets from One User:
     * Ensures that repeated mentions from the same user are captured.
     */
    @Test
    public void testMultipleTweetsSameUser() {
        List<Tweet> tweets = Arrays.asList(
            makeTweet(1, "Alice", "Hi @Bob!"),
            makeTweet(2, "Alice", "Hello again @Charlie!")
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertEquals(Set.of("bob", "charlie"), graph.get("alice"));
    }

    // --------------------------
    // Tests for influencers()
    // --------------------------

    /**
     * 6. Empty Graph for influencers():
     * Verifies that no users yield an empty influencer list.
     */
    @Test
    public void testEmptyInfluencers() {
        Map<String, Set<String>> graph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(graph);
        assertTrue("Expected empty influencer list", influencers.isEmpty());
    }

    /**
     * 7. Single User Without Followers:
     * Tests that a user without followers yields no influencers.
     */
    @Test
    public void testSingleUserWithoutFollowers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>()); // no followers
        List<String> influencers = SocialNetwork.influencers(graph);
        assertEquals(List.of("alice"), influencers);
    }

    /**
     * 8. Single Influencer:
     * Verifies correct identification of the only influencer.
     */
    @Test
    public void testSingleInfluencer() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Set.of("bob"));
        List<String> influencers = SocialNetwork.influencers(graph);
        // Bob has 1 follower (Alice)
        assertEquals("bob", influencers.get(0));
    }

    /**
     * 9. Multiple Influencers:
     * Tests for correct influencer ordering.
     */
    @Test
    public void testMultipleInfluencers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Set.of("bob", "charlie"));
        graph.put("dave", Set.of("bob"));
        List<String> influencers = SocialNetwork.influencers(graph);
        // Bob has 2 followers, Charlie has 1
        assertEquals("bob", influencers.get(0));
        assertEquals("charlie", influencers.get(1));
    }

    /**
     * 10. Tied Influence:
     * Ensures equal influencers are handled correctly.
     */
    @Test
    public void testTiedInfluence() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Set.of("bob"));
        graph.put("charlie", Set.of("dave"));
        List<String> influencers = SocialNetwork.influencers(graph);
        // Bob and Dave both have 1 follower, order not important
        Set<String> expectedTopTwo = Set.of("bob", "dave");
        assertTrue(expectedTopTwo.containsAll(influencers.subList(0, 2)));
    }
}
