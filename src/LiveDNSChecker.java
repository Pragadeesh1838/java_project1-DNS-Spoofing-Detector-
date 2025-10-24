import java.net.InetAddress;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class LiveDNSChecker extends DNSChecker {
    @Override
    public DetectionLog check(String domain, String expectedIp) {
        String allActualIpsString = "Lookup Failed";
        boolean isSpoofed = true;

        try {
            // This is the new, important line
            InetAddress[] allAddresses = InetAddress.getAllByName(domain);

            List<String> actualIpList = Arrays.stream(allAddresses)
                                              .map(InetAddress::getHostAddress)
                                              .collect(Collectors.toList());

            if (!actualIpList.isEmpty()) {
                allActualIpsString = String.join(", ", actualIpList);

                // The logic is now "contains" instead of "equals"
                isSpoofed = !actualIpList.contains(expectedIp);
            }

        } catch (Exception e) {
            System.err.println("Error during DNS lookup for " + domain + ": " + e.getMessage());
        }

        return new DetectionLog(domain, expectedIp, allActualIpsString, isSpoofed);
    }
}