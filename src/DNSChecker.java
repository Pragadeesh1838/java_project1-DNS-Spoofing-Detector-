public abstract class DNSChecker {
    public abstract DetectionLog check(String domain, String expectedIp);
}