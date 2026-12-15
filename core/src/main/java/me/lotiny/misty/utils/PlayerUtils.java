package me.lotiny.misty.utils;

import com.cryptomorin.xseries.XSound;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@UtilityClass
public class PlayerUtils {

    public void healPlayer(Player player) {
        player.setHealth(getMaxHealth(player));
    }

    public double getMaxHealth(Player player) {
        return player.getAttribute(Attribute.MAX_HEALTH).getValue();
    }

    public void setMaxHealth(Player player, double health) {
        player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
    }

    public ItemStack getItemInHand(Player player) {
        return player.getInventory().getItemInMainHand();
    }

    public void setItemInHand(Player player, ItemStack item) {
        player.getInventory().setItemInMainHand(item);
    }

    public ItemStack getItemInOffHand(Player player) {
        return player.getInventory().getItemInOffHand();
    }

    public void setItemInOffHand(Player player, ItemStack item) {
        player.getInventory().setItemInOffHand(item);
    }

    public void playSound(XSound sound, XSound fallback) {
        Bukkit.getOnlinePlayers().forEach(player -> playSound(player, sound, fallback));
    }

    public void playSound(XSound sound) {
        Bukkit.getOnlinePlayers().forEach(player -> playSound(player, sound));
    }

    public void playSound(Player player, XSound sound, XSound fallback) {
        playSound(player, sound.isSupported() ? sound : fallback);
    }

    public void playSound(Player player, XSound sound) {
        sound.play(player);
    }

    public void playSound(Location location, XSound sound, XSound fallback) {
        playSound(location, sound.isSupported() ? sound : fallback);
    }

    public void playSound(Location location, XSound sound) {
        sound.play(location);
    }
}
