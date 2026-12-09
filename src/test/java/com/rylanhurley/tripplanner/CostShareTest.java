package com.rylanhurley.tripplanner;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
class CostShareTest {

    @Autowired MockMvc mvc;
    @Autowired TripGroupRepository groupRepository;
    @Autowired TripRepository tripRepository;
    @Autowired CostItemRepository costItemRepository;

    private static CostItem item(String name, String amount, SplitType type) {
        CostItem c = new CostItem();
        c.setName(name);
        c.setAmount(new BigDecimal(amount));
        c.setSplitType(type);
        return c;
    }

    @Test
    void sharesShowEachItemForOnePerson() {
        List<CostItem> costs = List.of(item("Lodging", "1200.00", SplitType.SPLIT),
                item("Lift ticket", "90", SplitType.EACH));
        List<CostCalculator.Share> shares = CostCalculator.shares(costs, 6);
        assertEquals(2, shares.size());
        assertEquals("Lodging", shares.get(0).name());
        assertEquals(new BigDecimal("200.00"), shares.get(0).amount());
        assertEquals(new BigDecimal("90"), shares.get(1).amount());
    }

    @Test
    void sharesAlwaysAddUpToPerPerson() {
        List<CostItem> costs = List.of(item("A", "10.00", SplitType.SPLIT),
                item("B", "10.00", SplitType.SPLIT), item("C", "10.00", SplitType.SPLIT),
                item("D", "5.00", SplitType.EACH));
        BigDecimal sum = CostCalculator.shares(costs, 3).stream()
                .map(CostCalculator.Share::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, sum.compareTo(CostCalculator.perPerson(costs, 3)));
    }

    @Test
    void noCostsMeansNoShares() {
        assertTrue(CostCalculator.shares(List.of(), 4).isEmpty());
    }

    @Test
    void tripPageShowsTheBreakdownBehindTheTotal() throws Exception {
        TripGroup group = new TripGroup();
        group.setName("Colorado");
        groupRepository.save(group);
        Trip trip = new Trip();
        trip.setName("Breck");
        trip.setStartDate(LocalDate.now().plusDays(60));
        trip.setEndDate(LocalDate.now().plusDays(64));
        trip.setTargetSize(6);
        trip.setCommitDeadline(LocalDate.now().plusDays(30));
        trip.setTripGroup(group);
        tripRepository.save(trip);
        CostItem lodging = item("Cabin rental", "1200.00", SplitType.SPLIT);
        lodging.setTrip(trip);
        costItemRepository.save(lodging);

        String html = mvc.perform(get("/g/" + group.getInviteToken() + "/trips/" + trip.getId()))
                .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("id=\"share-target\""));
        assertTrue(html.contains("Cabin rental"));
        assertTrue(html.contains("$<span>200.00</span>"));
    }
}
