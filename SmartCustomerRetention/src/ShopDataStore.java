import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.Base64;

/** Stores each shopkeeper's records in a separate folder. */
public final class ShopDataStore {
    private ShopDataStore() {}

    private static Path folder(String username) {
        String safe = username.toLowerCase().replaceAll("[^a-z0-9_-]", "_");
        return Paths.get("data", safe);
    }
    private static String enc(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
    private static String dec(String s) {
        return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8);
    }
    public static void load(String username) {
        AppData.customers.clear(); AppData.products.clear(); AppData.purchases.clear();
        AppData.nextCustomerId = 1; AppData.nextProductId = 1; AppData.nextPurchaseId = 1;
        Path dir = folder(username);
        try {
            Files.createDirectories(dir);
            Path cf = dir.resolve("customers.csv");
            if (Files.exists(cf)) for (String line : Files.readAllLines(cf, StandardCharsets.UTF_8)) {
                String[] a=line.split("\\|",-1); if(a.length==3) try {
                    int id=Integer.parseInt(a[0]); AppData.customers.add(new Customer(id,dec(a[1]),dec(a[2])));
                    AppData.nextCustomerId=Math.max(AppData.nextCustomerId,id+1);
                } catch(Exception ignored){}
            }
            Path pf = dir.resolve("products.csv");
            if (Files.exists(pf)) for (String line : Files.readAllLines(pf, StandardCharsets.UTF_8)) {
                String[] a=line.split("\\|",-1); if(a.length==3) try {
                    int id=Integer.parseInt(a[0]); AppData.products.add(new Product(id,dec(a[1]),Integer.parseInt(a[2])));
                    AppData.nextProductId=Math.max(AppData.nextProductId,id+1);
                } catch(Exception ignored){}
            }
            Path rf = dir.resolve("purchases.csv");
            if (Files.exists(rf)) for (String line : Files.readAllLines(rf, StandardCharsets.UTF_8)) {
                String[] a=line.split("\\|",-1); if(a.length==5) try {
                    int id=Integer.parseInt(a[0]); AppData.purchases.add(new Purchase(id,Integer.parseInt(a[1]),Integer.parseInt(a[2]),LocalDate.parse(a[3]),LocalDate.parse(a[4])));
                    AppData.nextPurchaseId=Math.max(AppData.nextPurchaseId,id+1);
                } catch(Exception ignored){}
            }
        } catch(IOException e) { throw new RuntimeException("Could not load this shop's data.",e); }
    }
    public static void save(String username) {
        Path dir=folder(username);
        try {
            Files.createDirectories(dir);
            StringBuilder c=new StringBuilder();
            for(Customer x:AppData.customers) c.append(x.getCustomerId()).append('|').append(enc(x.getName())).append('|').append(enc(x.getPhone())).append('\n');
            Files.write(dir.resolve("customers.csv"),c.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder p=new StringBuilder();
            for(Product x:AppData.products) p.append(x.getProductId()).append('|').append(enc(x.getProductName())).append('|').append(x.getReorderCycleDays()).append('\n');
            Files.write(dir.resolve("products.csv"),p.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder r=new StringBuilder();
            for(Purchase x:AppData.purchases) r.append(x.getPurchaseId()).append('|').append(x.getCustomerId()).append('|').append(x.getProductId()).append('|').append(x.getPurchaseDate()).append('|').append(x.getExpectedFinishDate()).append('\n');
            Files.write(dir.resolve("purchases.csv"),r.toString().getBytes(StandardCharsets.UTF_8));
        } catch(IOException e) { throw new RuntimeException("Could not save this shop's data.",e); }
    }
}
