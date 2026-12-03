/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sinarmart.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sinarmart.model.Transaksi;

/**
 *
 * @author Akmal Alfarizqi
 */
public class AntreanKirim {
    private final List<Transaksi> riwayatLokal = new ArrayList<>();
    private final Path fileLokal;

    public AntreanKirim() {
        this("antrean_lokal.json");
    }

    public AntreanKirim(String pathFile) {
        this.fileLokal = Paths.get(pathFile);
    }

    public void catatDanKirim(Transaksi trx, LayananServer server) {
        if (!"lunas".equalsIgnoreCase(trx.getStatus())) {
            throw new IllegalStateException("Hanya transaksi lunas yang masuk antrean kirim.");
        }
        if (!riwayatLokal.contains(trx)) {
            riwayatLokal.add(trx);
        }

        if (server.isOnline()) {
            try {
                server.kirimTransaksi(trx);
                trx.setStatusKirim("Terkirim");
            } catch (Exception e) {
                trx.setStatusKirim("Menunggu kirim");
            }
        } else {
            trx.setStatusKirim("Menunggu kirim");
        }
        simpanKeJsonLokal();
    }

    public int kirimUlangAntrean(LayananServer server) {
        if (!server.isOnline()) {
            return 0;
        }
        int berhasil = 0;
        for (Transaksi trx : riwayatLokal) {
            if ("Menunggu kirim".equalsIgnoreCase(trx.getStatusKirim())) {
                try {
                    server.kirimTransaksi(trx);
                    trx.setStatusKirim("Terkirim");
                    berhasil++;
                } catch (Exception ignored) {
                    // Tetap Menunggu kirim jika gagal atau respons hilang
                }
            }
        }
        simpanKeJsonLokal();
        return berhasil;
    }

    private void simpanKeJsonLokal() {
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < riwayatLokal.size(); i++) {
            Transaksi t = riwayatLokal.get(i);
            json.append(String.format(
                    "  {\"no_transaksi\":\"%s\",\"kunci_idempoten\":\"%s\",\"total\":%.0f,\"status\":\"%s\",\"status_kirim\":\"%s\"}",
                    t.getNoTransaksi(), t.getKunciIdempoten(), t.getTotal(), t.getStatus(), t.getStatusKirim()));
            if (i < riwayatLokal.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }
        json.append("]");
        try {
            Files.writeString(fileLokal, json.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public List<Transaksi> getRiwayatLokal() {
        return Collections.unmodifiableList(riwayatLokal);
    }
}
