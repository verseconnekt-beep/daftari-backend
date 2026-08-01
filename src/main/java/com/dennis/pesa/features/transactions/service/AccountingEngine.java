package com.dennis.pesa.features.transactions.service;

import com.dennis.pesa.models.*;
import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionType;
import com.dennis.pesa.repository.AccountRepository;
import com.dennis.pesa.repository.JournalEntryLineRepository;
import com.dennis.pesa.repository.JournalEntryRepository;
import com.dennis.pesa.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AccountingEngine {

    private final JournalEntryRepository journalEntryRepository;
    private final JournalEntryLineRepository journalEntryLineRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public void createEntriesForConfirmedTransaction(TransactionEntity transaction) {
        if (transaction.getJournalEntryId() != null) {
            return;
        }
        if (transaction.getCategory() == null || transaction.getCategory().getAccount() == null) {
            return;
        }

        Account settlementAccount = resolveSettlementAccount(transaction.getBusiness(), transaction.getPaymentMethod());
        Account categoryAccount = transaction.getCategory().getAccount();

        JournalEntry journalEntry = new JournalEntry();
        journalEntry.setBusiness(transaction.getBusiness());
        journalEntry.setTransaction(transaction);
        journalEntry.setEntryDate(LocalDate.ofInstant(transaction.getTransactionDate(), java.time.ZoneOffset.UTC));
        journalEntry.setDescription("Auto-generated for transaction #" + transaction.getId());
        journalEntry.setIsManualAdjustment(Boolean.FALSE);
        JournalEntry savedEntry = journalEntryRepository.save(journalEntry);

        if (transaction.getType() == TransactionType.INCOME) {
            createLine(savedEntry, settlementAccount, transaction.getAmount(), BigDecimal.ZERO, "Settlement inflow");
            createLine(savedEntry, categoryAccount, BigDecimal.ZERO, transaction.getAmount(), "Income category credit");
        } else {
            createLine(savedEntry, categoryAccount, transaction.getAmount(), BigDecimal.ZERO, "Expense category debit");
            createLine(savedEntry, settlementAccount, BigDecimal.ZERO, transaction.getAmount(), "Settlement outflow");
        }

        transaction.setJournalEntryId(savedEntry.getId());
        transactionRepository.save(transaction);
    }

    private void createLine(JournalEntry entry, Account account, BigDecimal debit, BigDecimal credit, String description) {
        JournalEntryLine line = new JournalEntryLine();
        line.setJournalEntry(entry);
        line.setAccount(account);
        line.setDebitAmount(debit);
        line.setCreditAmount(credit);
        line.setDescription(description);
        journalEntryLineRepository.save(line);
    }

    private Account resolveSettlementAccount(Business business, PaymentMethod paymentMethod) {
        String accountName = switch (paymentMethod) {
            case MPESA -> "M-Pesa Float";
            case BANK -> "Bank Account";
            case CASH -> "Cash on Hand";
            case OTHER -> "Cash on Hand";
        };

        return accountRepository.findByBusinessIdAndNameIgnoreCase(business.getId(), accountName)
                .orElseThrow(() -> new IllegalArgumentException("Settlement account not found: " + accountName));
    }
}
