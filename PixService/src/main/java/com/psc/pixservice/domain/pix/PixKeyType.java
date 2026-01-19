package com.psc.pixservice.domain.pix;

public enum PixKeyType {

    CPF,
    CNPJ,
    EMAIL,
    PHONE,
    EVP;

    public boolean isRandom() {
        return this == EVP;
    }
}
