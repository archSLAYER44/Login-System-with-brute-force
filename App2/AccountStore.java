import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages saving and loading Accounts to a local file (accounts.json) 
 * so user accounts persist across app restarts.
 * Uses manual JSON string parsing to keep the app lightweight without extra dependencies.
 */
public class AccountStore {
    private static final String FILE_PATH = "accounts.json";
    private List<Account> accounts;

    public AccountStore() {
        this.accounts = new ArrayList<>();
        loadAccounts();
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void addAccount(Account account) {
        accounts.add(account);
        saveAccounts();
    }

    public void removeAccount(String id) {
        accounts.removeIf(acc -> acc.getId().equals(id));
        saveAccounts();
    }

    /**
     * Saves accounts to file using our custom JSON serializer in Account.java
     */
    private void saveAccounts() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH))) {
            out.println("[");
            for (int i = 0; i < accounts.size(); i++) {
                out.print("  " + accounts.get(i).toJson());
                if (i < accounts.size() - 1) {
                    out.println(",");
                } else {
                    out.println();
                }
            }
            out.println("]");
        } catch (IOException e) {
            System.err.println("Failed to save accounts: " + e.getMessage());
        }
    }

    /**
     * Loads accounts from file using rudimentary manual JSON parsing. 
     * Works fine for our controlled, flat account structure.
     */
    private void loadAccounts() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("{") && line.endsWith("}") || line.endsWith("},")) {
                    String clean = line.replaceAll("[{}\",]", ""); // strips brackets, quotes, commas
                    String[] parts = clean.split(":");             // split by colon
                    
                    // Basic flat extraction expecting: id:val issuer:val accountName:val secret:val
                    // Since account names might have colons (e.g. URI), we do a more resilient manual parse
                    
                    String id = extractJsonValue(line, "id");
                    String issuer = extractJsonValue(line, "issuer");
                    String accountName = extractJsonValue(line, "accountName");
                    String secret = extractJsonValue(line, "secret");
                    
                    if (id != null && secret != null) {
                        accounts.add(new Account(id, issuer, accountName, secret));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load accounts: " + e.getMessage());
        }
    }
    
    // Helper to extract a value from our specific flat JSON format
    private String extractJsonValue(String jsonLine, String key) {
        String search = "\"" + key + "\":\"";
        int start = jsonLine.indexOf(search);
        if (start == -1) return null;
        
        start += search.length();
        int end = jsonLine.indexOf("\"", start);
        if (end == -1) return null;
        
        // Unescape quotes
        return jsonLine.substring(start, end).replace("\\\"", "\"");
    }
}
