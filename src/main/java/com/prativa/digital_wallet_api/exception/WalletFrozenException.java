package com.prativa.digital_wallet_api.exception;

public class WalletFrozenException extends RuntimeException {
    public WalletFrozenException(String message) { super(message); }
}