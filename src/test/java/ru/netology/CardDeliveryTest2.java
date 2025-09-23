package ru.netology;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Selenide.*;



class CardDeliveryTest2 {

    public String generateDate(int days, String pattern) {
        return LocalDate.now().plusDays(days).format(DateTimeFormatter.ofPattern(pattern));
    }

    @Test
    void shouldAcceptOrderWithCalendarAlternative() {
        Selenide.open("http://localhost:9999");

        $("[data-test-id='city'] input").setValue("Мо");
        $$(".menu-item").find(Condition.text("Москва")).click();

        $("[data-test-id='date'] input").click();
        $(".calendar").shouldBe(Condition.visible);

        LocalDate futureDate = LocalDate.now().plusDays(7);
        String targetDateFormatted = futureDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        int targetDay = futureDate.getDayOfMonth();

        // Проверяем, нужно ли переключать месяц
        if (futureDate.getMonthValue() > LocalDate.now().getMonthValue()) {
            $("[data-step='1']").click();
            $(".calendar").shouldBe(Condition.visible);
        }

        $$(".calendar__day").find(Condition.exactText(String.valueOf(targetDay))).click();

        $("[data-test-id='name'] input").setValue("Иван Петров-Иванов");
        $("[data-test-id='phone'] input").setValue("+79219876543");
        $("[data-test-id='agreement'] .checkbox__box").click();
        $("button.button").click();

        $("[data-test-id='notification']")
                .shouldBe(Condition.visible, Duration.ofSeconds(15))
                .shouldHave(Condition.text("Встреча успешно забронирована на " + targetDateFormatted));
    }
}