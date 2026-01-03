package com.manideep.staybooking.repository;

import com.manideep.staybooking.entity.Hotel;
import com.manideep.staybooking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel,Long> {
    List<Hotel> findByUser(User user);
}
