package org.deryck.cloudchat.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bed {

    private Integer id;

    private Integer isEmpty;

    private Integer posX;

    private Integer posY;

    private String playerOpenId;

}
