package com.tour.dto;

import java.io.Serializable;
import java.sql.Timestamp;

/** 회원 DTO. 세션에 저장되므로 Serializable. (세션 저장 시 비밀번호 해시는 비운다) */
public class MemberDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int memberNo;
    private String memberId;
    private String memberPw;
    private String memberName;
    private Timestamp createdAt;

    public MemberDTO() {}

    public int getMemberNo() { return memberNo; }
    public void setMemberNo(int memberNo) { this.memberNo = memberNo; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getMemberPw() { return memberPw; }
    public void setMemberPw(String memberPw) { this.memberPw = memberPw; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
