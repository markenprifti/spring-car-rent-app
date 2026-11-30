package com.finalexample.demo.controller;

import com.finalexample.demo.model.request.AddReservationRequest;
import com.finalexample.demo.model.response.MyReservationsResponse;
import com.finalexample.demo.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.finalexample.demo.exception.InvalidReservationException;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class MyUserController extends BaseController{

    private final ReservationService reservationService;

    @PostMapping("/reserve")
    public String reserveCarForUser(@ModelAttribute("addReservationRequest")AddReservationRequest addReservationRequest,
                                    Model model) {

        String username = extractUsername();
        addReservationRequest.setUsername(username);

        // Add reservation
        boolean added;

        try{
            added = reservationService.addReservation(addReservationRequest);
        } catch (InvalidReservationException e) {
            return error(e.getMessage(), model);
        }

        if (added) {

            return success("Reservation was added successfully", model);
        }

        return error("This car is reserved on these dates." +
                " Please provide a different range.", model);

    }

    @GetMapping("/reserve")
    public String myReservationView(@PageableDefault(value = 0, size = 5) Pageable pageable, Model model){

        String username = extractUsername();
        MyReservationsResponse myReservationsResponse = reservationService.getReservationsByUsername(username, pageable);

        model.addAttribute("myReservationResponse", myReservationsResponse);

        return ok("my-reservations", model);
    }
}
