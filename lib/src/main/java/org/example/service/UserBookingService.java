package org.example.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entities.Train;
import org.example.entities.User;
import org.example.utilies.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class UserBookingService {

    private User user;


    private List<User> userList;

    private final TrainService trainService = new TrainService();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String USER_PATH = "../java/org/localDb/users.json";

    public UserBookingService(User user) throws IOException {
        this.user = user;
        loadUser();
    }

    public UserBookingService() throws IOException {
        loadUser();
    }

    public List<User> loadUser() throws IOException {
        File user = new File(USER_PATH);

        return objectMapper.readValue(user, new TypeReference<List<User>>() {
        });
    }


    public Boolean loginUser() {
        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getPassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    public Boolean signUp(User user1) {
        try {
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    // JSON ----> Object ( USER ) --> Deserialization;
    // Object ----> JSON ---> Serialization

    public void fetchBooking() {
        user.printTickets();
    }

    public Boolean cancelBooking(String ticketId) throws IOException {
        userList.stream().anyMatch(user -> user.getTicketsBooked().removeIf(ticket -> ticket.getTicketId().equals(ticketId)));
        saveUserListToFile();
        return Boolean.FALSE;
    }

    private void saveUserListToFile() throws IOException {
        File userFile = new File(USER_PATH);
        objectMapper.writeValue(userFile, userList);
    }

    public List<Train> getTrains(String source, String destination) {
        try {
            return trainService.searchTrains(source, destination);
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }


    public List<List<Integer>> fetchSeats(Train train) {
        return train.getSeats();
    }

    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try {
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true; // Booking successful
                } else {
                    return false; // Seat is already booked
                }
            } else {
                return false; // Invalid row or seat index
            }
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }
}
