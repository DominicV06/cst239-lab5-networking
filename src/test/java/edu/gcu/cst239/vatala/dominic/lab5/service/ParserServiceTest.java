package edu.gcu.cst239.vatala.dominic.lab5.service;

import static org.junit.jupiter.api.Assertions.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import edu.gcu.cst239.vatala.dominic.lab5.model.Person;

/** Deterministic command tests; no network port or socket is opened. */
class ParserServiceTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private DataService data;
    private ParserService parser;

    @BeforeEach void setUp() {
        data = new DataService(new ArrayList<>(java.util.List.of(
                new Person(1, "Alice", 25), new Person(2, "Bob", 30), new Person(3, "Charlie", 35))));
        parser = new ParserService(data);
    }
    private JsonNode response(String command) throws Exception { return mapper.readTree(parser.processMessage(command)); }

    @Test void allReturnsAllPeople() throws Exception { assertEquals(3, response("ALL").size()); }
    @Test void getReturnsPerson() throws Exception { assertEquals("Bob", response("GET 2").get(0).get("name").asText()); }
    @Test void missingPersonReturnsEmptyList() throws Exception { assertTrue(response("GET 999").isEmpty()); }
    @Test void addChangesSubsequentResults() throws Exception {
        assertEquals(1, response("ADD 10 Dana 22").size());
        assertEquals("Dana", response("GET 10").get(0).get("name").asText());
    }
    @Test void duplicateIdReturnsError() throws Exception {
        assertTrue(response("ADD 2 Dana 22").get(0).asText().contains("Duplicate id"));
    }
    @Test void deleteRemovesPerson() throws Exception {
        response("DELETE 2"); assertTrue(response("GET 2").isEmpty());
    }
    @Test void deleteMissingPersonReturnsEmptyList() throws Exception { assertTrue(response("DELETE 999").isEmpty()); }
    @Test void findAlMatchesAliceRegardlessOfCase() throws Exception {
        // Arrange: controlled sample data in setUp.
        // Act
        JsonNode result = response("FIND al");
        // Assert
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).get("name").asText());
        assertEquals(1, response("find AL").size());
    }
    @Test void findReturnsEmptyWhenNoNamesMatch() throws Exception { assertTrue(response("FIND zzz").isEmpty()); }
    @Test void findRequiresExactlyOneArgument() throws Exception {
        assertTrue(response("FIND").get(0).asText().contains("Usage: FIND name"));
        assertTrue(response("FIND Alice Bob").get(0).asText().contains("Usage: FIND name"));
    }
    @Test void unknownCommandReturnsError() throws Exception { assertTrue(response("DANCE").get(0).asText().startsWith("ERROR:")); }
    @Test void blankOrNullCommandReturnsError() throws Exception {
        assertTrue(response("  ").get(0).asText().startsWith("ERROR:"));
        assertTrue(mapper.readTree(parser.processMessage(null)).get(0).asText().startsWith("ERROR:"));
    }
    @Test void malformedArgumentsReturnErrors() throws Exception {
        assertTrue(response("GET x").get(0).asText().contains("Invalid id"));
        assertTrue(response("ADD 5 Jim x").get(0).asText().contains("Invalid age"));
        assertTrue(response("DELETE").get(0).asText().contains("Usage"));
        assertTrue(response("ALL extra").get(0).asText().contains("Usage"));
    }
    @Test void invalidPersonValuesReturnErrors() throws Exception {
        assertTrue(response("ADD 0 Jim 20").get(0).asText().startsWith("ERROR:"));
        assertTrue(response("ADD 5 Jim -1").get(0).asText().startsWith("ERROR:"));
    }
}
