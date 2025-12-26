package com.skill.SkillTrade.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "settings")
public class Settings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // General Settings
    @Column(name = "site_name")
    private String siteName = "SkillTrade Maroc";

    @Column(name = "site_slogan")
    private String siteSlogan = "Échangez vos compétences";

    @Column(name = "contact_email")
    private String contactEmail = "contact@skilltrade.ma";

    @Column(name = "contact_phone")
    private String contactPhone = "+212 5XX XX XX XX";

    @Column(name = "site_address")
    private String siteAddress = "Casablanca, Maroc";

    @Column(name = "default_currency")
    private String defaultCurrency = "MAD";

    @Column(name = "timezone")
    private String timezone = "Africa/Casablanca";

    @Column(name = "maintenance_mode")
    private boolean maintenanceMode = false;

    @Column(name = "registration_enabled")
    private boolean registrationEnabled = true;

    // Payment Settings
    @Column(name = "platform_commission")
    private double platformCommission = 10.0;

    @Column(name = "tva_rate")
    private double tvaRate = 20.0;

    @Column(name = "minimum_withdrawal")
    private double minimumWithdrawal = 100.0;

    @Column(name = "paypal_enabled")
    private boolean paypalEnabled = true;

    @Column(name = "stripe_enabled")
    private boolean stripeEnabled = true;

    @Column(name = "bank_transfer_enabled")
    private boolean bankTransferEnabled = false;

    @Column(name = "cash_payment_enabled")
    private boolean cashPaymentEnabled = false;

    // Security Settings
    @Column(name = "two_factor_auth")
    private boolean twoFactorAuth = false;

    @Column(name = "email_verification")
    private boolean emailVerification = true;

    @Column(name = "phone_verification")
    private boolean phoneVerification = false;

    @Column(name = "session_timeout")
    private int sessionTimeout = 120;

    @Column(name = "max_login_attempts")
    private int maxLoginAttempts = 5;

    @Column(name = "captcha_enabled")
    private boolean captchaEnabled = true;

    @Column(name = "brute_force_protection")
    private boolean bruteForceProtection = true;

    // Notification Settings
    @Column(name = "email_new_users")
    private boolean emailNewUsers = true;

    @Column(name = "email_new_services")
    private boolean emailNewServices = true;

    @Column(name = "email_transactions")
    private boolean emailTransactions = true;

    @Column(name = "email_reports")
    private boolean emailReports = true;

    @Column(name = "app_new_users")
    private boolean appNewUsers = true;

    @Column(name = "app_pending_services")
    private boolean appPendingServices = true;

    @Column(name = "app_new_reports")
    private boolean appNewReports = true;

    // Appearance Settings
    @Column(name = "theme")
    private String theme = "light";

    @Column(name = "primary_color")
    private String primaryColor = "#9777cc";

    @Column(name = "logo_path")
    private String logoPath;

    @Column(name = "favicon_path")
    private String faviconPath;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public Settings() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }

    public String getSiteSlogan() { return siteSlogan; }
    public void setSiteSlogan(String siteSlogan) { this.siteSlogan = siteSlogan; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getSiteAddress() { return siteAddress; }
    public void setSiteAddress(String siteAddress) { this.siteAddress = siteAddress; }

    public String getDefaultCurrency() { return defaultCurrency; }
    public void setDefaultCurrency(String defaultCurrency) { this.defaultCurrency = defaultCurrency; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public boolean isMaintenanceMode() { return maintenanceMode; }
    public void setMaintenanceMode(boolean maintenanceMode) { this.maintenanceMode = maintenanceMode; }

    public boolean isRegistrationEnabled() { return registrationEnabled; }
    public void setRegistrationEnabled(boolean registrationEnabled) { this.registrationEnabled = registrationEnabled; }

    public double getPlatformCommission() { return platformCommission; }
    public void setPlatformCommission(double platformCommission) { this.platformCommission = platformCommission; }

    public double getTvaRate() { return tvaRate; }
    public void setTvaRate(double tvaRate) { this.tvaRate = tvaRate; }

    public double getMinimumWithdrawal() { return minimumWithdrawal; }
    public void setMinimumWithdrawal(double minimumWithdrawal) { this.minimumWithdrawal = minimumWithdrawal; }

    public boolean isPaypalEnabled() { return paypalEnabled; }
    public void setPaypalEnabled(boolean paypalEnabled) { this.paypalEnabled = paypalEnabled; }

    public boolean isStripeEnabled() { return stripeEnabled; }
    public void setStripeEnabled(boolean stripeEnabled) { this.stripeEnabled = stripeEnabled; }

    public boolean isBankTransferEnabled() { return bankTransferEnabled; }
    public void setBankTransferEnabled(boolean bankTransferEnabled) { this.bankTransferEnabled = bankTransferEnabled; }

    public boolean isCashPaymentEnabled() { return cashPaymentEnabled; }
    public void setCashPaymentEnabled(boolean cashPaymentEnabled) { this.cashPaymentEnabled = cashPaymentEnabled; }

    public boolean isTwoFactorAuth() { return twoFactorAuth; }
    public void setTwoFactorAuth(boolean twoFactorAuth) { this.twoFactorAuth = twoFactorAuth; }

    public boolean isEmailVerification() { return emailVerification; }
    public void setEmailVerification(boolean emailVerification) { this.emailVerification = emailVerification; }

    public boolean isPhoneVerification() { return phoneVerification; }
    public void setPhoneVerification(boolean phoneVerification) { this.phoneVerification = phoneVerification; }

    public int getSessionTimeout() { return sessionTimeout; }
    public void setSessionTimeout(int sessionTimeout) { this.sessionTimeout = sessionTimeout; }

    public int getMaxLoginAttempts() { return maxLoginAttempts; }
    public void setMaxLoginAttempts(int maxLoginAttempts) { this.maxLoginAttempts = maxLoginAttempts; }

    public boolean isCaptchaEnabled() { return captchaEnabled; }
    public void setCaptchaEnabled(boolean captchaEnabled) { this.captchaEnabled = captchaEnabled; }

    public boolean isBruteForceProtection() { return bruteForceProtection; }
    public void setBruteForceProtection(boolean bruteForceProtection) { this.bruteForceProtection = bruteForceProtection; }

    public boolean isEmailNewUsers() { return emailNewUsers; }
    public void setEmailNewUsers(boolean emailNewUsers) { this.emailNewUsers = emailNewUsers; }

    public boolean isEmailNewServices() { return emailNewServices; }
    public void setEmailNewServices(boolean emailNewServices) { this.emailNewServices = emailNewServices; }

    public boolean isEmailTransactions() { return emailTransactions; }
    public void setEmailTransactions(boolean emailTransactions) { this.emailTransactions = emailTransactions; }

    public boolean isEmailReports() { return emailReports; }
    public void setEmailReports(boolean emailReports) { this.emailReports = emailReports; }

    public boolean isAppNewUsers() { return appNewUsers; }
    public void setAppNewUsers(boolean appNewUsers) { this.appNewUsers = appNewUsers; }

    public boolean isAppPendingServices() { return appPendingServices; }
    public void setAppPendingServices(boolean appPendingServices) { this.appPendingServices = appPendingServices; }

    public boolean isAppNewReports() { return appNewReports; }
    public void setAppNewReports(boolean appNewReports) { this.appNewReports = appNewReports; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(String primaryColor) { this.primaryColor = primaryColor; }

    public String getLogoPath() { return logoPath; }
    public void setLogoPath(String logoPath) { this.logoPath = logoPath; }

    public String getFaviconPath() { return faviconPath; }
    public void setFaviconPath(String faviconPath) { this.faviconPath = faviconPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
