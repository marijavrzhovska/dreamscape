package com.example.dreamscape_1.dto.aviationstack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class LiveDto {

    @JsonProperty("updated")
    private String updated;

    @JsonProperty("latitude")
    private Double latitude;

    @JsonProperty("longitude")
    private Double longitude;

    @JsonProperty("altitude")
    private Double altitude;

    @JsonProperty("direction")
    private Double direction;

    @JsonProperty("speed_horizontal")
    private Double speedHorizontal;

    @JsonProperty("speed_vertical")
    private Double speedVertical;

    @JsonProperty("is_ground")
    private Boolean isGround;
}