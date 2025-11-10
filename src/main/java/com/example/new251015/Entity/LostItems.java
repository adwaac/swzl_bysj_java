package com.example.new251015.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LostItems {
    private int id;
    private int UserId_Found;
    private String ImageURL;
    private String PHash;
    private String Lat_Lon;
    private String Text;
    private String Location;
    private int Status;
    private String Category;//类别
    private String Brand;
    private String Views;
    private String UserId_Cla;
    private LocalDateTime FoundTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime ExpireTime;
}
