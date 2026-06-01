package org.example.touragency.service.impl;

import org.example.touragency.dto.response.TourResponseDto;
import org.example.touragency.exception.NotFoundException;
import org.example.touragency.model.entity.Tour;
import org.example.touragency.model.entity.User;
import org.example.touragency.repository.*;
import org.example.touragency.service.abstractions.NotificationEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TourServiceImplTest {

    @Mock
    private TourRepository tourRepository;
    @Mock
    private  UserRepository userRepository;
    @Mock
    private RatingRepository ratingRepository;
    @Mock
    private RatingCounterRepository ratingCounterRepository;
    @Mock
    private  FavTourRepository favTourRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private NotificationEventPublisher eventPublisher;

    @InjectMocks
    private TourServiceImpl tourService;

    @Test
    void getTourById_Success() {

        UUID tourId = UUID.randomUUID();

        User agency =  new User();
        agency.setId(UUID.randomUUID());
        agency.setFullName("Travel Agency");

        Tour tour = new Tour();
        tour.setId(tourId);
        tour.setTitle("Test Maldives Tour");
        tour.setViews(10L);
        tour.setAgency(agency);
        tour.setStartDate(LocalDate.now().plusDays(1));
        tour.setReturnDate(LocalDate.now().plusDays(5));
        tour.setPrice(BigDecimal.valueOf(1000));

        when(tourRepository.findById(tourId)).thenReturn(Optional.of(tour));

        TourResponseDto result = tourService.getTourById(tourId);

        assertNotNull(result);
        assertEquals("Test Maldives Tour",result.getTitle());
        assertEquals(11L, tour.getViews());

        verify(tourRepository, times(1)).findById(tourId);
        verify(tourRepository, times(1)).save(tour);
    }

    @Test
    void getTourById_ThrowsException() {
        UUID tourId = UUID.randomUUID();

        when(tourRepository.findById(tourId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> tourService.getTourById(tourId));

        verify(tourRepository, times(1)).findById(tourId);
        verify(tourRepository, never()).save(any());
    }

    @Test
    void deleteTourById_Success() {
        UUID tourId = UUID.randomUUID();
        UUID agencyId = UUID.randomUUID();

        User agency =  new User();
        agency.setId(agencyId);
        agency.setFullName("Travel Agency");

        Tour tour = new Tour();
        tour.setId(tourId);
        tour.setTitle("Test Maldives Tour");
        tour.setViews(10L);
        tour.setAgency(agency);
        tour.setStartDate(LocalDate.now().plusDays(1));
        tour.setReturnDate(LocalDate.now().plusDays(5));
        tour.setPrice(BigDecimal.valueOf(1000));

        when(tourRepository.findById(tourId)).thenReturn(Optional.of(tour));
        when(userRepository.findById(agencyId)).thenReturn(Optional.of(agency));

        tourService.deleteTour(agencyId, tourId);

        verify(tourRepository, times(1)).findById(tourId);
        verify(userRepository, times(1)).findById(agencyId);

        verify(ratingRepository, times(1)).deleteByTourId(tourId);
        verify(ratingCounterRepository, times(1)).deleteByTourId(tourId);
        verify(favTourRepository, times(1)).deleteByTourId(tourId);
        verify(bookingRepository, times(1)).deleteByTourId(tourId);

        verify(tourRepository, times(1)).delete(tour);

    }
}
