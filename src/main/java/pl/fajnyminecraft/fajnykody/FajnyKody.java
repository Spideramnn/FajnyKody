
package pl.fajnyminecraft.fajnykody;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Locale;

public class FajnyKody extends JavaPlugin {

    private File codesFile;
    private YamlConfiguration codes;
    private final SecureRandom random = new SecureRandom();

    @Override
    public void onEnable() {
        codesFile = new File(getDataFolder(), "codes.yml");

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        if (!codesFile.exists()) {
            try {
                codesFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("Nie można utworzyć codes.yml!");
            }
        }

        codes = YamlConfiguration.loadConfiguration(codesFile);

        getLogger().info("FajnyKody zostal uruchomiony!");
    }

    private void saveCodes() {
        try {
            codes.save(codesFile);
        } catch (IOException e) {
            getLogger().severe("Nie udalo sie zapisac kodow!");
        }
    }

    private String generateCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder("FM-");

        for (int i = 0; i < 10; i++) {
            if (i == 5) code.append("-");
            code.append(chars.charAt(random.nextInt(chars.length())));
        }

        return code.toString();
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (command.getName().equalsIgnoreCase("kod")) {

            if (!(sender instanceof Player player)) {
                sender.sendMessage("Tej komendy moze uzyc tylko gracz.");
                return true;
            }

            if (args.length != 1) {
                player.sendMessage("§b§lFAJNYMINECRAFT §8» §fUzycie: §b/kod <kod>");
                return true;
            }

            String code = args[0].toUpperCase(Locale.ROOT);
            String path = "codes." + code;

            if (!codes.contains(path)) {
                player.sendMessage("§cTen kod jest nieprawidlowy!");
                return true;
            }

            if (codes.getBoolean(path + ".used")) {
                player.sendMessage("§cTen kod zostal juz wykorzystany!");
                return true;
            }

            String reward = codes.getString(path + ".command");

            if (reward == null || reward.isBlank()) {
                player.sendMessage("§cKod nie ma przypisanej nagrody!");
                return true;
            }

            String consoleCommand = reward.replace(
                    "{player}",
                    player.getName()
            );

            codes.set(path + ".used", true);
            codes.set(path + ".used-by", player.getUniqueId().toString());
            saveCodes();

            Bukkit.dispatchCommand(
                    Bukkit.getConsoleSender(),
                    consoleCommand
            );

            player.sendMessage("§aKod zostal aktywowany!");
            player.sendMessage("§7Dziekujemy za zakupy w FajnyMinecraft!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("kody")) {

            if (!sender.hasPermission("fajnykody.admin")) {
                sender.sendMessage("§cNie masz uprawnien!");
                return true;
            }

            if (args.length >= 3 &&
                    args[0].equalsIgnoreCase("generuj")) {

                String product = args[1];

                StringBuilder reward = new StringBuilder();

                for (int i = 2; i < args.length; i++) {
                    if (i > 2) reward.append(" ");
                    reward.append(args[i]);
                }

                String code;

                do {
                    code = generateCode();
                } while (codes.contains("codes." + code));

                String path = "codes." + code;

                codes.set(path + ".product", product);
                codes.set(path + ".command", reward.toString());
                codes.set(path + ".used", false);

                saveCodes();

                sender.sendMessage("§aWygenerowano kod!");
                sender.sendMessage("§bKod: §f" + code);
                sender.sendMessage("§7Produkt: §f" + product);
                return true;
            }

            if (args.length == 2 &&
                    args[0].equalsIgnoreCase("unieważnij")) {

                String code = args[1].toUpperCase(Locale.ROOT);
                String path = "codes." + code;

                if (!codes.contains(path)) {
                    sender.sendMessage("§cNie znaleziono kodu!");
                    return true;
                }

                codes.set(path + ".used", true);
                saveCodes();

                sender.sendMessage("§aKod zostal uniewazniony!");
                return true;
            }

            sender.sendMessage("§b§lFAJNYKODY §8- §7Pomoc");
            sender.sendMessage("§f/kody generuj <produkt> <komenda>");
            sender.sendMessage("§f/kody unieważnij <kod>");
            return true;
        }

        return false;
    }
}
