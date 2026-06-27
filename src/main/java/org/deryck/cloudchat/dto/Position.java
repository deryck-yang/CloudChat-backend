package org.deryck.cloudchat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Position {

    private String openId;

    private Integer posX;

    private Integer posY;

}
