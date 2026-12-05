package com.example.shopcart;

import com.example.shopcart.business.Cart;
import com.example.shopcart.business.LineItem;
import com.example.shopcart.business.Product;
import com.example.shopcart.business.User;
import com.example.shopcart.data.ProductIO;
import com.example.shopcart.data.UserIO;
import com.example.shopcart.servlet.CartServlet;
import com.example.shopcart.servlet.EmailListServlet;
import com.example.shopcart.servlet.ProductsServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class Phase1To3Test {

    private static final String PRODUCTS_PATH =
            Path.of("src/main/webapp/WEB-INF/products.txt").toAbsolutePath().toString();

    private HttpSession createMapSession(Map<String, Object> store) {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute(anyString())).thenAnswer(inv -> store.get(inv.getArgument(0)));
        doAnswer(inv -> {
            store.put(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
        return session;
    }

    @Test
    void testProductIOAndModelFormatting() throws Exception {
        ArrayList<Product> products = ProductIO.getProducts(PRODUCTS_PATH);
        assertEquals(4, products.size());

        Product p = ProductIO.getProduct("8601", PRODUCTS_PATH);
        assertNotNull(p);
        assertEquals("86 (the band) - True Life Songs and Pictures", p.getDesc());
        assertEquals("$14.95", p.getPriceCurrencyFormat());

        LineItem item = new LineItem(p, 2);
        assertEquals("$29.90", item.getTotalCurrencyFormat());
    }

    @Test
    void testProductsServletLoadsProductsToSession() throws Exception {
        ServletContext sc = mock(ServletContext.class);
        ServletConfig cfg = mock(ServletConfig.class);
        RequestDispatcher rd = mock(RequestDispatcher.class);
        when(cfg.getServletContext()).thenReturn(sc);
        when(sc.getRealPath("/WEB-INF/products.txt")).thenReturn(PRODUCTS_PATH);
        when(sc.getRequestDispatcher("/index.jsp")).thenReturn(rd);

        ProductsServlet servlet = new ProductsServlet();
        servlet.init(cfg);

        Map<String, Object> sessionStore = new HashMap<>();
        HttpSession session = createMapSession(sessionStore);
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(req.getMethod()).thenReturn("GET");
        when(req.getSession()).thenReturn(session);

        servlet.service(req, resp);

        @SuppressWarnings("unchecked")
        ArrayList<Product> loaded = (ArrayList<Product>) sessionStore.get("products");
        assertNotNull(loaded);
        assertEquals(4, loaded.size());
        verify(rd).forward(req, resp);
    }

    @Test
    void testCartServletAddUpdateInvalidAndGetRemove() throws Exception {
        ServletContext sc = mock(ServletContext.class);
        ServletConfig cfg = mock(ServletConfig.class);
        RequestDispatcher rdCart = mock(RequestDispatcher.class);
        when(cfg.getServletContext()).thenReturn(sc);
        when(sc.getRealPath("/WEB-INF/products.txt")).thenReturn(PRODUCTS_PATH);
        when(sc.getRequestDispatcher("/your_cart.jsp")).thenReturn(rdCart);

        CartServlet servlet = new CartServlet();
        servlet.init(cfg);

        Map<String, Object> sessionStore = new HashMap<>();
        HttpSession session = createMapSession(sessionStore);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        // 1. Add product 8601 twice via POST -> quantity accumulates to 2
        for (int i = 0; i < 2; i++) {
            HttpServletRequest req = mock(HttpServletRequest.class);
            when(req.getMethod()).thenReturn("POST");
            when(req.getSession()).thenReturn(session);
            when(req.getParameter("action")).thenReturn("add");
            when(req.getParameter("productCode")).thenReturn("8601");
            servlet.service(req, resp);
        }
        Cart cart = (Cart) sessionStore.get("cart");
        assertNotNull(cart);
        assertEquals(1, cart.getCount());
        assertEquals(2, cart.getItems().get(0).getQuantity());
        assertEquals("$29.90", cart.getItems().get(0).getTotalCurrencyFormat());

        // 2. Update quantity to 5 via POST
        HttpServletRequest reqUpdate = mock(HttpServletRequest.class);
        when(reqUpdate.getMethod()).thenReturn("POST");
        when(reqUpdate.getSession()).thenReturn(session);
        when(reqUpdate.getParameter("action")).thenReturn("cart");
        when(reqUpdate.getParameter("productCode")).thenReturn("8601");
        when(reqUpdate.getParameter("quantity")).thenReturn("5");
        servlet.service(reqUpdate, resp);
        assertEquals(5, cart.getItems().get(0).getQuantity());
        assertEquals("$74.75", cart.getItems().get(0).getTotalCurrencyFormat());

        // 3. Invalid quantity "abc" resets safely to 1
        HttpServletRequest reqBad = mock(HttpServletRequest.class);
        when(reqBad.getMethod()).thenReturn("POST");
        when(reqBad.getSession()).thenReturn(session);
        when(reqBad.getParameter("action")).thenReturn("cart");
        when(reqBad.getParameter("productCode")).thenReturn("8601");
        when(reqBad.getParameter("quantity")).thenReturn("abc");
        servlet.service(reqBad, resp);
        assertEquals(1, cart.getItems().get(0).getQuantity());

        // 4. Ex 7-3: Remove via GET URL rewriting (quantity=0)
        HttpServletRequest reqRemoveGet = mock(HttpServletRequest.class);
        when(reqRemoveGet.getMethod()).thenReturn("GET");
        when(reqRemoveGet.getSession()).thenReturn(session);
        when(reqRemoveGet.getParameter("action")).thenReturn("cart");
        when(reqRemoveGet.getParameter("productCode")).thenReturn("8601");
        when(reqRemoveGet.getParameter("quantity")).thenReturn("0");
        servlet.service(reqRemoveGet, resp);
        assertEquals(0, cart.getCount());
    }

    @Test
    void testEmailListServletReadsUsersFromFile(@TempDir Path tempDir) throws Exception {
        Path emailFile = tempDir.resolve("EmailList.txt");
        Files.writeString(emailFile, "jsmith@gmail.com|John|Smith\njoel@murach.com|Joel|Murach\n");

        ServletContext sc = mock(ServletContext.class);
        ServletConfig cfg = mock(ServletConfig.class);
        RequestDispatcher rdThanks = mock(RequestDispatcher.class);
        when(cfg.getServletContext()).thenReturn(sc);
        when(sc.getRealPath("/WEB-INF/EmailList.txt")).thenReturn(emailFile.toString());
        when(sc.getRequestDispatcher("/thanks-email.jsp")).thenReturn(rdThanks);

        EmailListServlet servlet = new EmailListServlet();
        servlet.init(cfg);

        Map<String, Object> sessionStore = new HashMap<>();
        HttpSession session = createMapSession(sessionStore);
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(req.getMethod()).thenReturn("POST");
        when(req.getSession()).thenReturn(session);
        when(req.getParameter("action")).thenReturn("add");
        when(req.getParameter("email")).thenReturn("test@example.com");
        when(req.getParameter("firstName")).thenReturn("Duc");
        when(req.getParameter("lastName")).thenReturn("Vu");

        servlet.service(req, resp);

        verify(req).setAttribute(eq("currentDate"), any(Date.class));
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(req).setAttribute(eq("user"), userCaptor.capture());
        assertEquals("test@example.com", userCaptor.getValue().getEmail());

        @SuppressWarnings("unchecked")
        ArrayList<User> users = (ArrayList<User>) sessionStore.get("users");
        assertNotNull(users);
        assertEquals(3, users.size());
        assertEquals("jsmith@gmail.com", users.get(0).getEmail());
        assertEquals("joel@murach.com", users.get(1).getEmail());
        assertNotNull(UserIO.getUser("test@example.com", emailFile.toString()));
        verify(rdThanks).forward(req, resp);
    }
}
