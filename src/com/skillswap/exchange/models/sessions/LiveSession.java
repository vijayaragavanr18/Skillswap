package com.skillswap.exchange.models.sessions;

/**
 * A live interactive session (video/in-person).
 */
public class LiveSession extends Session {
    private String meetingLink;
    private String location;

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
