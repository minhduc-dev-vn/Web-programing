package com.example.shopcart;

import com.example.shopcart.business.Product;
import com.example.shopcart.business.User;
import com.example.shopcart.servlet.DownloadServlet;
import com.example.shopcart.util.CookieUtil;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DownloadServletTest {

    private static final String PRODUCTS_PATH =
            Path.of("src/main/webapp/WEB-INF/products.txt").toAbsolutePath().toString();

    private HttpSession createMapSession(Map<String, Object> store) {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute(anyString())).thenAnswer(inv -> store.get(inv.getArgument(0)));
        doAnswer(inv -> {
            store.put(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
        doAnswer(inv -> {
            store.remove(inv.getArgument(0));
            return null;
        }).when(session).removeAttribute(anyString());
        return session;
    }

    @Test
    void testCookieUtilHandlesNullAndFindsValue() {
        assertEquals("", CookieUtil.getCookieValue(null, "userEmail"));
        Cookie[] cookies = {new Cookie("JSESSIONID", "abc"), new Cookie("userEmail", "a@b.com")};
        assertEquals("a@b.com", CookieUtil.getCookieValue(cookies, "userEmail"));
        assertEquals("", CookieUtil.getCookieValue(cookies, "missing"));
    }

    @Test
    void testCheckUserStoresProductObjectAndRedirectsNewUserToRegister(@TempDir Path tempDir) throws Exception {
        Path emailFile = tempDir.resolve("EmailList.txt");
        ServletContext sc = mock(ServletContext.class);
        ServletConfig cfg = mock(ServletConfig.class);
        RequestDispatcher rdRegister = mock(RequestDispatcher.class);
        when(cfg.getServletContext()).thenReturn(sc);
        when(sc.getRealPath("/WEB-INF/products.txt")).thenReturn(PRODUCTS_PATH);
        when(sc.getRealPath("/WEB-INF/EmailList.txt")).thenReturn(emailFile.toString());
        when(sc.getRequestDispatcher("/register.jsp")).thenReturn(rdRegister);

        DownloadServlet servlet = new DownloadServlet();
        servlet.init(cfg);

        Map<String, Object> sessionStore = new HashMap<>();
        HttpSession session = createMapSession(sessionStore);
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(req.getMethod()).thenReturn("GET");
        when(req.getSession()).thenReturn(session);
        when(req.getParameter("action")).thenReturn("checkUser");
        when(req.getParameter("productCode")).thenReturn("pf01");
        when(req.getCookies()).thenReturn(null);

        servlet.service(req, resp);

        // Ex 7-2: Full Product object saved to session
        Product savedProduct = (Product) sessionStore.get("product");
        assertNotNull(savedProduct);
        assertEquals("pf01", savedProduct.getId());
        assertEquals("Paddlefoot - The first CD", savedProduct.getDesc());
        verify(rdRegister).forward(req, resp);
    }

    @Test
    void testRegisterUserSetsThreeYearUserEmailCookieAndForwardsToDownload(@TempDir Path tempDir) throws Exception {
        Path emailFile = tempDir.resolve("EmailList.txt");
        ServletContext sc = mock(ServletContext.class);
        ServletConfig cfg = mock(ServletConfig.class);
        RequestDispatcher rdDownload = mock(RequestDispatcher.class);
        when(cfg.getServletContext()).thenReturn(sc);
        when(sc.getRealPath("/WEB-INF/EmailList.txt")).thenReturn(emailFile.toString());
        when(sc.getRequestDispatcher("/download.jsp")).thenReturn(rdDownload);

        DownloadServlet servlet = new DownloadServlet();
        servlet.init(cfg);

        Map<String, Object> sessionStore = new HashMap<>();
        sessionStore.put("product", new Product("8601", "86 (the band) - True Life Songs and Pictures", 14.95));
        HttpSession session = createMapSession(sessionStore);
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(req.getMethod()).thenReturn("POST");
        when(req.getSession()).thenReturn(session);
        when(req.getParameter("action")).thenReturn("registerUser");
        when(req.getParameter("email")).thenReturn("duc@example.com");
        when(req.getParameter("firstName")).thenReturn("Duc");
        when(req.getParameter("lastName")).thenReturn("Vu");

        servlet.service(req, resp);

        // Ex 7-1: Cookie named userEmail with 3-year maxAge
        ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(resp).addCookie(cookieCaptor.capture());
        Cookie emailCookie = cookieCaptor.getValue();
        assertEquals("userEmail", emailCookie.getName());
        assertEquals("duc@example.com", emailCookie.getValue());
        assertEquals(60 * 60 * 24 * 365 * 3, emailCookie.getMaxAge());
        assertEquals("/", emailCookie.getPath());

        User savedUser = (User) sessionStore.get("user");
        assertNotNull(savedUser);
        assertEquals("duc@example.com", savedUser.getEmail());
        verify(rdDownload).forward(req, resp);
    }

    @Test
    void testCheckUserRestoresUserFromCookieAndDeleteCookiesClearsIt(@TempDir Path tempDir) throws Exception {
        Path emailFile = tempDir.resolve("EmailList.txt");
        Files.writeString(emailFile, "duc@example.com|Duc|Vu\n");

        ServletContext sc = mock(ServletContext.class);
        ServletConfig cfg = mock(ServletConfig.class);
        RequestDispatcher rdDownload = mock(RequestDispatcher.class);
        RequestDispatcher rdDelete = mock(RequestDispatcher.class);
        when(cfg.getServletContext()).thenReturn(sc);
        when(sc.getRealPath("/WEB-INF/products.txt")).thenReturn(PRODUCTS_PATH);
        when(sc.getRealPath("/WEB-INF/EmailList.txt")).thenReturn(emailFile.toString());
        when(sc.getRequestDispatcher("/download.jsp")).thenReturn(rdDownload);
        when(sc.getRequestDispatcher("/delete_cookies.jsp")).thenReturn(rdDelete);

        DownloadServlet servlet = new DownloadServlet();
        servlet.init(cfg);

        // 1. Returning user with userEmail cookie skips registration
        Map<String, Object> sessionStore = new HashMap<>();
        HttpSession session = createMapSession(sessionStore);
        HttpServletRequest reqCheck = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        Cookie existingCookie = new Cookie("userEmail", "duc@example.com");
        when(reqCheck.getMethod()).thenReturn("GET");
        when(reqCheck.getSession()).thenReturn(session);
        when(reqCheck.getParameter("action")).thenReturn("checkUser");
        when(reqCheck.getParameter("productCode")).thenReturn("jr01");
        when(reqCheck.getCookies()).thenReturn(new Cookie[]{new Cookie("JSESSIONID", "xyz"), existingCookie});

        servlet.service(reqCheck, resp);

        User restored = (User) sessionStore.get("user");
        assertNotNull(restored);
        assertEquals("Duc", restored.getFirstName());
        assertEquals("jr01", ((Product) sessionStore.get("product")).getId());
        verify(rdDownload).forward(reqCheck, resp);

        // 2. Delete cookies sets maxAge=0 on userEmail (keeps JSESSIONID) and removes session user
        HttpServletRequest reqDel = mock(HttpServletRequest.class);
        when(reqDel.getMethod()).thenReturn("GET");
        when(reqDel.getSession()).thenReturn(session);
        when(reqDel.getParameter("action")).thenReturn("deleteCookies");
        when(reqDel.getCookies()).thenReturn(new Cookie[]{new Cookie("JSESSIONID", "xyz"), existingCookie});

        servlet.service(reqDel, resp);

        ArgumentCaptor<Cookie> deletedCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(resp).addCookie(deletedCaptor.capture());
        assertEquals("userEmail", deletedCaptor.getValue().getName());
        assertEquals(0, deletedCaptor.getValue().getMaxAge());
        assertNull(sessionStore.get("user"));
        verify(rdDelete).forward(reqDel, resp);
    }
}
