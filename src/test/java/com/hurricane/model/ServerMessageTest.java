package com.hurricane.model;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// Tests for messages between a household and the volunteer helping them.
//
// +--------------------------------+-------------------------------------------------+
// | Test                           | Reasoning                                       |
// +--------------------------------+-------------------------------------------------+
// | household messages volunteer   | the household can write to its volunteer        |
// | volunteer messages household   | the volunteer can write back                    |
// | message keeps sender           | each side has to see who wrote what             |
// | message text is trimmed        | extra spaces around a message are dropped       |
// | message is saved               | the conversation has to last after a restart    |
// | no volunteer yet               | there is nobody to message before assignment    |
// | someone else on the request    | only the household and its volunteer can write  |
// | logged out                     | nobody is there to send it                      |
// | blank message                  | an empty message is not sent                    |
// | null message                   | null is refused, no crash                       |
// | message too long               | messages stop at 500 characters                 |
// | can message, household         | the household sees the message button           |
// | can message, null request      | null is refused, no crash                       |
// +--------------------------------+-------------------------------------------------+
//
// Author: Max Vogel
public class ServerMessageTest extends ServerTestBase {
    private ReliefRequest request;

    // A request from the victim that the volunteer has taken
    @Before
    public void setupRequest() {
        server.registerUser(victim);
        server.registerUser(volunteer);
        request = testRequest();
        request.setAssignedVolunteer(volunteer);
        request.setStatus(ReliefRequestStatus.ASSIGNED);
        server.submitRequest(request);
    }

    @Test
    public void testHouseholdMessagesVolunteer() {
        loginAs(victim);
        assertTrue(server.sendMessage(request, "Thank you for coming"));
    }

    @Test
    public void testVolunteerMessagesHousehold() {
        loginAs(volunteer);
        assertTrue(server.sendMessage(request, "On my way"));
    }

    @Test
    public void testMessageKeepsSender() {
        loginAs(volunteer);
        server.sendMessage(request, "On my way");
        assertEquals("volunteerone", request.getMessages().get(0).getSender());
    }

    @Test
    public void testMessageTextIsTrimmed() {
        loginAs(victim);
        server.sendMessage(request, "   Gate code is 1234   ");
        assertEquals("Gate code is 1234", request.getMessages().get(0).getText());
    }

    @Test
    public void testMessageIsSavedToFile() {
        loginAs(victim);
        server.sendMessage(request, "Thank you for coming");
        assertEquals("Thank you for coming", newDataManager().loadRequests().get(0).getMessages().get(0).getText());
    }

    @Test
    public void testNoMessagesBeforeVolunteerIsAssigned() {
        ReliefRequest open = testRequest();
        server.submitRequest(open);
        loginAs(victim);
        assertFalse(server.sendMessage(open, "Hello?"));
    }

    @Test
    public void testOtherUserCannotMessage() {
        loginAs(admin);
        assertFalse(server.sendMessage(request, "Hello"));
    }

    @Test
    public void testLoggedOutCannotMessage() {
        assertFalse(server.sendMessage(request, "Hello"));
    }

    @Test
    public void testBlankMessageIsNotSent() {
        loginAs(victim);
        assertFalse(server.sendMessage(request, "   "));
    }

    @Test
    public void testNullMessageIsNotSent() {
        loginAs(victim);
        assertFalse(server.sendMessage(request, null));
    }

    @Test
    public void testTooLongMessageIsNotSent() {
        loginAs(victim);
        assertFalse(server.sendMessage(request, "a".repeat(Server.MAX_MESSAGE_LENGTH + 1)));
    }

    @Test
    public void testHouseholdCanMessage() {
        loginAs(victim);
        assertTrue(server.canMessage(request));
    }

    @Test
    public void testCanMessageNullRequestIsFalse() {
        loginAs(victim);
        assertFalse(server.canMessage(null));
    }
}
