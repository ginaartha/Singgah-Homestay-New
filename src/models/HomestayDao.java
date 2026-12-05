package models;

import java.util.List;
import models.UserSession.VillaData;

public class HomestayDao implements Dao<VillaData, Integer> {

    @Override
    public List<VillaData> findAll() {
        return DatabaseHelper.getApprovedVillas();
    }

    @Override
    public VillaData findById(Integer id) {
        return DatabaseHelper.getApprovedVillas().stream()
            .filter(v -> v.id == id)
            .findFirst()
            .orElse(null);
    }

    @Override
    public void save(VillaData v) {
        DatabaseHelper.saveVilla(
            null, v.idPemilik, v.name, v.regency, v.fullAddress,
            v.maxGuests, v.facilities, v.pricePerNight, v.imagePath, v.imageData
        );
    }

    @Override
    public void update(VillaData v) {
        DatabaseHelper.saveVilla(
            v.id, v.idPemilik, v.name, v.regency, v.fullAddress,
            v.maxGuests, v.facilities, v.pricePerNight, v.imagePath, v.imageData
        );
    }
}