package com.skillswap.exchange.models.verification;

/**
 * Represents a certificate for a verified skill.
 */
public class Certificate {
    private int certificateId;
    private int userSkillId;
    private String certificateName;
    private String issuingAuthority;
    private String certificateUrl;

    public int getCertificateId() { return certificateId; }
    public void setCertificateId(int certificateId) { this.certificateId = certificateId; }

    public int getUserSkillId() { return userSkillId; }
    public void setUserSkillId(int userSkillId) { this.userSkillId = userSkillId; }

    public String getCertificateName() { return certificateName; }
    public void setCertificateName(String certificateName) { this.certificateName = certificateName; }

    public String getIssuingAuthority() { return issuingAuthority; }
    public void setIssuingAuthority(String issuingAuthority) { this.issuingAuthority = issuingAuthority; }

    public String getCertificateUrl() { return certificateUrl; }
    public void setCertificateUrl(String certificateUrl) { this.certificateUrl = certificateUrl; }
}
