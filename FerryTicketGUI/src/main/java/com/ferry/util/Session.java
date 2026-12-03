package com.ferry.util;

import com.ferry.model.Account;

public class Session {
    private static Account currentAccount;
    public static Account getCurrentAccount() { return currentAccount; }
    public static void setCurrentAccount(Account account) { currentAccount = account; }
    public static void clear() { currentAccount = null; }
}
