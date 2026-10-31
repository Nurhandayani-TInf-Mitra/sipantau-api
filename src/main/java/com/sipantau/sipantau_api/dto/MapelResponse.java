package com.sipantau.sipantau_api.dto;

public class MapelResponse {

    private Integer idMapel;
    private String namaMapel;

    public MapelResponse(Integer idMapel, String namaMapel) {
        this.idMapel = idMapel;
        this.namaMapel = namaMapel;
    }

    public Integer getIdMapel() {
        return idMapel;
    }

    public String getNamaMapel() {
        return namaMapel;
    }
}
