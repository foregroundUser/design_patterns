package smartcity.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartcity.core.CityController;
import smartcity.core.CityMode;
import smartcity.core.singleton.EventLog;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class SystemTest {

    @BeforeEach
    void setUp() {
        CityController.getInstance().reset();
        EventLog.getInstance().clear();
    }

    private static String run(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new ConsoleMenu(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)), out).start();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void adminSwitchesToNightModeAndSeesStatus() {
        String output = run("admin\nadmin123\n3\n1\n0\n");

        assertTrue(output.contains("Xush kelibsiz, admin"));
        assertTrue(output.contains("Tungi rejim yoqildi"));
        assertTrue(output.contains("8/8 yoqiq"));
        assertEquals(CityMode.NIGHT, CityController.getInstance().getMode());
    }

    @Test
    void wrongPasswordAsksAgain() {
        String output = run("admin\nwrong\noperator\nop123\n0\n");

        assertTrue(output.contains("Login yoki parol noto'g'ri"));
        assertTrue(output.contains("Xush kelibsiz, operator"));
    }

    @Test
    void guestSeesOnlyAllowedItemsAndIsDeniedHiddenOnes() {
        String output = run("\n5\n0\n");

        assertTrue(output.contains("Xush kelibsiz, guest"));
        assertFalse(output.contains("Favqulodda rejim\n"));
        assertTrue(output.contains("Ruxsat yo'q"));
        assertEquals(CityMode.DAY, CityController.getInstance().getMode());
    }

    @Test
    void invalidInputDoesNotCrash() {
        String output = run("operator\nop123\nabc\n99\n9\nyuz\n500\n60\n0\n");

        assertTrue(output.contains("Bunday band yo'q: abc"));
        assertTrue(output.contains("Bunday band yo'q: 99"));
        assertTrue(output.contains("0 dan 100 gacha raqam kiriting"));
        assertTrue(output.contains("Yorqinlik 60% ga o'rnatildi"));
    }

    @Test
    void operatorTurnsOnOneDistrict() {
        String output = run("operator\nop123\n7\n1\n6\n0\n");

        assertTrue(output.contains("Chilonzor tumani yoqildi"));
        assertTrue(output.contains("- L-1 [ON, 100%]"));
        assertTrue(output.contains("- L-5 [OFF]"));
    }

    @Test
    void endOfInputExitsGracefully() {
        String output = assertDoesNotThrow(() -> run("admin\nadmin123\n"));

        assertTrue(output.contains("Xayr!"));
    }
}
