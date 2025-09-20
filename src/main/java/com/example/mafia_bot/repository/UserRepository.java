package com.example.mafia_bot.repository;

import com.example.mafia_bot.exception.UserListIsNullException;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Repository
@NoArgsConstructor
public class UserRepository {

    private Map<String, List<String>> userList;
    private List<String> times;
    private List<String> users;

    public void openAnEntry() {
        if (userList == null) {
            userList = new HashMap<>();
            times = new LinkedList<>();
            users = new ArrayList<>();
        }
    }

    public void closeAnEntry() {
        if (userList != null) {
            userList = null;
            times = null;
            users = null;
        }
    }

    public void addNewUserToList(String userNick, String time) {
        if (userList == null) {
            throw new UserListIsNullException("userList is null");
        }
        if (users.contains(userNick)){
            throw new IllegalArgumentException("user is sign up before");
        }
        if (time == null) {
            throw new IllegalArgumentException("time is null");
        }
        if (userNick == null) {
            throw new IllegalArgumentException("username is null");
        }
        if (times.contains(time)) {
            userList.get(time).add(userNick);
        } else{
            userList.computeIfAbsent(time, k->new ArrayList<>()).add(userNick);
            users.add(userNick);
            sortedAndAddTimes(time);
        }
    }

    public int countTimes() {
        return times.size();
    }

    public String getTimeN(int num){
        return times.get(num);
    }

    public int getCountUsersOnTime(String time){
        return userList.get(time).size();
    }

    public String getUserN(String time, int num) {
        return userList.get(time).get(num);
    }

    private void sortedAndAddTimes(String newTime){
        String[] newT = newTime.split(":");
        Long newHour = Long.parseLong(newT[0]);

        for (int i = 0; i < times.size(); i++) {
            String[] old = times.get(i).split(":");
            Long oldHour = Long.parseLong(old[0]);

            if (newHour.equals(oldHour)){
                times.add(i+1, newTime);
                return;
            }
        }
        times.add(newTime);
    }
}
