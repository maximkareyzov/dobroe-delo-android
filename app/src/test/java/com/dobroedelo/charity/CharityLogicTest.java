package com.dobroedelo.charity;

import com.dobroedelo.charity.data.CharityRepository;
import com.dobroedelo.charity.data.SeedData;
import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.Donation;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class CharityLogicTest {

    @Test
    public void filterCampaigns_FiltersByCategoryAndSearch() {
        List<Campaign> all = SeedData.createCampaigns();

        List<Campaign> animals = CharityRepository.filterCampaigns(all, "Животные", "");
        assertEquals(1, animals.size());
        assertEquals("camp_lapa", animals.get(0).getId());

        List<Campaign> byQuery = CharityRepository.filterCampaigns(all, SeedData.CATEGORY_ALL, "миши");
        assertEquals(1, byQuery.size());
        assertEquals("camp_misha", byQuery.get(0).getId());
    }

    @Test
    public void validateDonationAmount_ChecksBounds() {
        assertNotNull(CharityRepository.validateDonationAmount(0L));
        assertNotNull(CharityRepository.validateDonationAmount(5L));
        assertNull(CharityRepository.validateDonationAmount(100L));
        assertNull(CharityRepository.validateDonationAmount(500L));
        assertNotNull(CharityRepository.validateDonationAmount(50_000_000L));
    }

    @Test
    public void profileMetrics_SumAndUniqueDeeds() {
        List<Donation> seed = SeedData.createInitialDonations(System.currentTimeMillis());
        List<Donation> userDonations = seed.subList(2, 5); // 500 + 300 + 1000 по 3 разным сборам

        assertEquals(1800L, CharityRepository.calculateTotalDonated(userDonations));
        assertEquals(3, CharityRepository.countUniqueCampaigns(userDonations));
    }
}
