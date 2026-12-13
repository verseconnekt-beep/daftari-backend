package com.dennis.pesa.features.onboarding.service;

import com.dennis.pesa.models.Account;
import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.Category;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.models.enums.AccountType;
import com.dennis.pesa.models.enums.CategoryType;
import com.dennis.pesa.repository.AccountRepository;
import com.dennis.pesa.repository.BusinessRepository;
import com.dennis.pesa.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class BusinessBootstrapService {

    private final BusinessRepository businessRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    public void ensureDefaultBusinessSetup(UserEntity owner, String businessName, String businessType, List<String> paymentChannels) {
        if (businessRepository.existsByOwnerId(owner.getId())) {
            log.debug("Business bootstrap skipped: ownerId={} already has business", owner.getId());
            return;
        }

        log.info("Business bootstrap started: ownerId={}, businessName={}, businessType={}",
                owner.getId(), businessName, businessType);

        Business business = createBusiness(owner, businessName, businessType, paymentChannels);
        Map<String, Account> accounts = seedDefaultAccounts(business);
        seedDefaultCategories(business, accounts);
        log.info("Business bootstrap completed: businessId={}, ownerId={}", business.getId(), owner.getId());
    }

    private Business createBusiness(UserEntity owner, String businessName, String businessType, List<String> paymentChannels) {
        Set<String> channels = normalizeChannels(paymentChannels);
        Business business = new Business();
        business.setOwner(owner);
        business.setBusinessName(businessName.trim());
        business.setBusinessType(businessType.trim().toUpperCase(Locale.ROOT));
        business.setCurrency("KES");
        business.setTaxEnabled(Boolean.FALSE);
        business.setTaxRate(new BigDecimal("16.00"));
        business.setMpesaEnabled(channels.contains("MPESA"));
        business.setBankSmsEnabled(channels.contains("BANK_SMS"));
        business.setCashEnabled(channels.contains("CASH"));
        business.setBackupEnabled(Boolean.TRUE);
        business.setBackupEncryptionKey(null);
        return businessRepository.save(business);
    }

    private Set<String> normalizeChannels(List<String> paymentChannels) {
        if (paymentChannels == null || paymentChannels.isEmpty()) {
            throw new IllegalArgumentException("At least one payment channel is required");
        }

        //        Set<String> allowed = Set.of("MPESA", "BANK_SMS", "CASH");
//        if (!allowed.containsAll(channels)) {
//            throw new IllegalArgumentException("Payment channels must be from: MPESA, BANK_SMS, CASH");
//        }
        return paymentChannels.stream()
                .map(String::trim)
                .map(String::toUpperCase)
                .collect(Collectors.toSet());
    }

    private Map<String, Account> seedDefaultAccounts(Business business) {
        Account assets = saveAccount(business, "Assets", AccountType.ASSET, null);
        Account liabilities = saveAccount(business, "Liabilities", AccountType.LIABILITY, null);
        Account equity = saveAccount(business, "Equity", AccountType.EQUITY, null);
        Account income = saveAccount(business, "Income", AccountType.INCOME, null);
        Account expenses = saveAccount(business, "Expenses", AccountType.EXPENSE, null);

        Map<String, Account> ids = new HashMap<>();
        ids.put("MPESA_FLOAT", saveAccount(business, "M-Pesa Float", AccountType.ASSET, assets));
        ids.put("BANK_ACCOUNT", saveAccount(business, "Bank Account", AccountType.ASSET, assets));
        ids.put("CASH_ON_HAND", saveAccount(business, "Cash on Hand", AccountType.ASSET, assets));
        ids.put("ACCOUNTS_RECEIVABLE", saveAccount(business, "Accounts Receivable (Debtors)", AccountType.ASSET, assets));
        ids.put("INVENTORY", saveAccount(business, "Inventory", AccountType.ASSET, assets));

        ids.put("ACCOUNTS_PAYABLE", saveAccount(business, "Accounts Payable (Creditors)", AccountType.LIABILITY, liabilities));
        ids.put("LOANS", saveAccount(business, "Loans", AccountType.LIABILITY, liabilities));

        ids.put("OWNER_EQUITY", saveAccount(business, "Owner's Equity", AccountType.EQUITY, equity));
        ids.put("RETAINED_EARNINGS", saveAccount(business, "Retained Earnings", AccountType.EQUITY, equity));

        ids.put("SALES_REVENUE", saveAccount(business, "Sales Revenue", AccountType.INCOME, income));
        ids.put("SERVICE_REVENUE", saveAccount(business, "Service Revenue", AccountType.INCOME, income));
        ids.put("OTHER_INCOME", saveAccount(business, "Other Income", AccountType.INCOME, income));

        ids.put("COGS", saveAccount(business, "Cost of Goods Sold", AccountType.EXPENSE, expenses));
        ids.put("RENT_EXPENSE", saveAccount(business, "Rent Expense", AccountType.EXPENSE, expenses));
        ids.put("SALARY_EXPENSE", saveAccount(business, "Salary & Wages Expense", AccountType.EXPENSE, expenses));
        ids.put("UTILITIES_EXPENSE", saveAccount(business, "Utilities Expense", AccountType.EXPENSE, expenses));
        ids.put("FUEL_TRANSPORT_EXPENSE", saveAccount(business, "Fuel & Transport Expense", AccountType.EXPENSE, expenses));
        ids.put("AIRTIME_DATA_EXPENSE", saveAccount(business, "Airtime & Data Expense", AccountType.EXPENSE, expenses));
        ids.put("OTHER_EXPENSE", saveAccount(business, "Other Expense", AccountType.EXPENSE, expenses));

        return ids;
    }

    private Account saveAccount(Business business, String name, AccountType type, Account parent) {
        Account account = new Account();
        account.setBusiness(business);
        account.setName(name);
        account.setAccountType(type);
        account.setParent(parent);
        account.setIsActive(Boolean.TRUE);
        return accountRepository.save(account);
    }

    private void seedDefaultCategories(Business business, Map<String, Account> accounts) {
        saveCategory(business, "Goods Sold", CategoryType.INCOME, accounts.get("SALES_REVENUE"));
        saveCategory(business, "Service Rendered", CategoryType.INCOME, accounts.get("SERVICE_REVENUE"));
        saveCategory(business, "Debt Repayment Received", CategoryType.INCOME, accounts.get("ACCOUNTS_RECEIVABLE"));
        saveCategory(business, "Other Income", CategoryType.INCOME, accounts.get("OTHER_INCOME"));
        saveCategory(business, "Inventory Purchase", CategoryType.EXPENSE, accounts.get("COGS"));
        saveCategory(business, "Rent", CategoryType.EXPENSE, accounts.get("RENT_EXPENSE"));
        saveCategory(business, "Salary & Wages", CategoryType.EXPENSE, accounts.get("SALARY_EXPENSE"));
        saveCategory(business, "Utilities", CategoryType.EXPENSE, accounts.get("UTILITIES_EXPENSE"));
        saveCategory(business, "Fuel & Transport", CategoryType.EXPENSE, accounts.get("FUEL_TRANSPORT_EXPENSE"));
        saveCategory(business, "Airtime & Data", CategoryType.EXPENSE, accounts.get("AIRTIME_DATA_EXPENSE"));
        saveCategory(business, "Other Expense", CategoryType.EXPENSE, accounts.get("OTHER_EXPENSE"));
    }

    private void saveCategory(Business business, String name, CategoryType type, Account account) {
        Category category = new Category();
        category.setBusiness(business);
        category.setName(name);
        category.setType(type);
        category.setAccount(account);
        category.setIsDefault(Boolean.TRUE);
        categoryRepository.save(category);
    }
}
