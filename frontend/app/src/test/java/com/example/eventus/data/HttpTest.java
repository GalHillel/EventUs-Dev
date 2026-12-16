package com.example.eventus.data;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.net.ConnectException;

public class HttpTest {
    private static final String UNKNOWN = "Something went wrong. Try again";

    @Test
    public void showsTheMessageOfTheServer() {
        assertEquals("You already joined", Http.errorMessage("{\"message\":\"You already joined\",\"statusCode\":409}"));
    }

    @Test
    public void showsTheFirstOfManyFormErrors() {
        assertEquals("Pick a date", Http.errorMessage("{\"message\":[\"Pick a date\",\"Add a name\"],\"statusCode\":400}"));
    }

    @Test
    public void neverShowsAnAnswerItDoesNotUnderstand() {
        for (String body : new String[]{"", "<html>502</html>", "[]", "{}", "{\"message\":[]}", "null"}) {
            assertEquals(body, UNKNOWN, Http.errorMessage(body));
        }
    }

    @Test
    public void explainsAFailedConnection() {
        assertEquals("Cannot reach the server. Check your connection and try again", Http.describe(new ConnectException("10.0.2.2")));
        assertEquals("No such event", Http.describe(new ServerSideException(404, "No such event")));
        assertEquals(UNKNOWN, Http.describe(new IllegalStateException("internal")));
    }
}
