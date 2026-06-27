package org.deryck.cloudchat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatMsg {

    private String openId;

    private String msg;
}
