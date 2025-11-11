package com.javatechie.service;

import com.javatechie.entity.Seat;
import com.javatechie.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieTicketBookingService {

    @Autowired
    private SeatRepository repository;

    @Transactional
    public Seat bookSeatOptimisticLocking(Long seatId){
        Seat seat = repository.findById(seatId).orElseThrow(()->new RuntimeException("seat not found with "+ seatId));
        if(seat.isBooked()){
            throw new RuntimeException("Seat already booked with seat id "+seatId);
        }
        seat.setBooked(true);
        return repository.save(seat);
    }

    @Transactional
    public void bookSeatWithPessimistic(Long seatId){
        System.out.println(Thread.currentThread().getName() + " is attempting to fetch the seat");
        //fetch the seat with Pessimistic lock
        Seat seat = repository.findByIdAndLock(seatId);

        System.out.println(Thread.currentThread().getName() + " acquired the lock for seat id " + seatId);
        if (seat.isBooked()) {
            System.out.println(Thread.currentThread().getName() + " failed Seat Id " + seatId + " is already booked ");
            throw new RuntimeException("Seat already booked !");
        }
        //booking
        System.out.println(Thread.currentThread().getName() + " booking the seat " + seatId);
        seat.setBooked(true);
        //version check will occurs here
        repository.save(seat);
        System.out.println(Thread.currentThread().getName() + " successfully book the seat with ID " + seatId);
    }

}
