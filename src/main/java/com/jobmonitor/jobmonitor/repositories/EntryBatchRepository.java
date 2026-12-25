package com.jobmonitor.jobmonitor.repositories;

import com.jobmonitor.jobmonitor.records.EntryRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Repository
public class EntryBatchRepository {
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;

    public EntryBatchRepository(JdbcTemplate jdbcTemplate, PlatformTransactionManager transactionManager){
        this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public boolean batchInsert(List<EntryRecord> entries){
        String sql = """
                INSERT INTO entries
                (customer_id, processed_at, rejected_reason, source_file, validity, job_id)
                VALUES (?,?,?,?,?,?)
                """;

        try {
            transactionTemplate.executeWithoutResult(status -> {
                jdbcTemplate.batchUpdate(sql, entries, 1000,
                        (ps, entry) ->
                        {
                            ps.setInt(1, entry.getCustomerId());
                            ps.setObject(2, entry.getProcessedAt());
                            ps.setString(3, entry.getRejectedReason());
                            ps.setString(4, entry.getSourceFile());
                            ps.setBoolean(5, entry.getValidity());
                            ps.setInt(6, entry.getJobId());
                        }
                    );
            });
        }
        catch (Exception e){
            return false;
        }

        return true;
    }
}
