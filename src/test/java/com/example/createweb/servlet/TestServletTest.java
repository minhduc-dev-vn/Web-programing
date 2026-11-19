package com.example.createweb.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TestServletTest {

    private TestServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseBody;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new TestServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        responseBody = new StringWriter();

        when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
    }

    @Test
    void doGetReturnsExpectedPlainTextResponse() throws Exception {
        servlet.doGet(request, response);

        verifyResponse("TestServlet Get" + System.lineSeparator());
    }

    @Test
    void doPostReturnsExpectedPlainTextResponse() throws Exception {
        servlet.doPost(request, response);

        verifyResponse("TestServlet Post" + System.lineSeparator());
    }

    private void verifyResponse(String expectedBody) {
        verify(response).setContentType("text/plain");
        verify(response).setCharacterEncoding("UTF-8");
        assertEquals(expectedBody, responseBody.toString());
    }
}
