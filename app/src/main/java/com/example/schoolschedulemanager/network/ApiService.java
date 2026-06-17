package com.example.schoolschedulemanager.network;

import com.example.schoolschedulemanager.database.entity.Assignment;
import com.example.schoolschedulemanager.database.entity.ClassSchedule;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @GET("api/assignments")
    Call<List<Assignment>> getOnlineAssignments();

    @POST("api/assignments")
    Call<Assignment> syncAssignmentOnline(@Body Assignment newAssignment);

    @POST("api/schedules")
    Call<ClassSchedule> syncScheduleOnline(@Body ClassSchedule schedule);
}
