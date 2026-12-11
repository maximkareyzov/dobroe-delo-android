package com.dobroedelo.charity;

import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.model.UserProfile;
import com.dobroedelo.charity.util.FormatUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CampaignAndFormatTest {

    @Test
    public void campaignProgressAndRemaining_AreCalculatedCorrectly() {
        Campaign c = new Campaign(
                "c1", "f1", "Фонд", "Сбор", "", "", "Дети",
                200_000L, 124_000L, 248, 6, true, "children"
        );
        assertEquals(62, c.getProgressPercent());
        assertEquals(76_000L, c.getRemainingAmount());

        // перевыполнение цели не превышает 100% и остаток не уходит в минус
        c.setCollectedAmount(250_000L);
        assertEquals(100, c.getProgressPercent());
        assertEquals(0L, c.getRemainingAmount());
    }

    @Test
    public void formatUtils_FormatsRublesAndPluralization() {
        assertEquals("124 000 ₽", FormatUtils.formatRubles(124_000L));
        assertEquals("1 человек помог", FormatUtils.formatDonorsCount(1));
        assertEquals("3 человека помогли", FormatUtils.formatDonorsCount(3));
        assertEquals("12 человек помогли", FormatUtils.formatDonorsCount(12));
        assertEquals("Остался 1 день", FormatUtils.formatDaysLeft(1));
        assertEquals("Осталось 3 дня", FormatUtils.formatDaysLeft(3));
        assertEquals("Осталось 8 дней", FormatUtils.formatDaysLeft(8));
    }

    @Test
    public void userInitialsAndAnonymousDonorDisplay() {
        UserProfile u = new UserProfile("u1", "Максим Яшин", "maxim@example.com");
        assertEquals("МЯ", u.getInitials());

        Donation anon = new Donation("d1", "c1", "Сбор", "Фонд", "u1", "Максим",
                500L, false, true, "СБП", "", 0L);
        assertEquals("Аноним", anon.getDisplayDonorName());
    }
}
