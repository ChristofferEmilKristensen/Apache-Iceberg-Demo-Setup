package com.example;

import java.io.IOException;
import java.util.Spliterator;

import org.apache.hadoop.conf.Configuration;
import org.apache.iceberg.hadoop.HadoopCatalog;
import org.apache.iceberg.io.CloseableIterable;
import org.apache.iceberg.Table;
import org.apache.iceberg.catalog.Catalog;
import org.apache.iceberg.catalog.TableIdentifier;
import org.apache.iceberg.data.IcebergGenerics;
import org.apache.iceberg.TableScan;

import org.apache.iceberg.data.Record;

import org.apache.iceberg.TableScan;
import org.apache.iceberg.expressions.Expression;
import org.apache.iceberg.expressions.Expressions;
import org.apache.iceberg.data.Record;
import org.apache.iceberg.data.parquet.GenericParquetReaders;
import org.apache.iceberg.io.CloseableIterable;

/**
 * Hello world!
 *
 */
public class App 
{
    private static Catalog getCatalog() {
        Configuration hadoopConf = new Configuration();
            hadoopConf.setBoolean("hadoop.native.io.enabled", false);

        String warehousePath = "file:///C:\\Users\\ChristofferKristense\\OneDrive - Stretch\\Dokument\\GIT\\iceberg-demo-java\\warehouse";
                Catalog catalog = new HadoopCatalog(hadoopConf, warehousePath);

                return catalog;
    }

    private static void loadCatalogWithExpression(org.apache.iceberg.Table table, Expression filter) throws IOException {
        
        try (
            CloseableIterable<Record> filtered = IcebergGenerics.read(table)
            .where(filter)
            .build()) {
                for (Record r : filtered) {
                System.out.println(r);
            }
            }
    }

    public static void main( String[] args ) throws IOException
    {
        //iceberg query
        System.out.println( "Hello World!" );
        Catalog catalog = getCatalog();

        TableIdentifier tableId = TableIdentifier.of("default", "taxi_dataset");
        Table table = catalog.loadTable(tableId);

        TableScan scan = table.newScan();

        try (CloseableIterable<Record> records = IcebergGenerics.read(table).build()) {
            long count = records.spliterator().getExactSizeIfKnown();
            System.out.println("Unfiltered count: " + count);
        }


          // Filtered scan: tip_amount > 10
        try (CloseableIterable<Record> filtered = IcebergGenerics.read(table)
                .where(Expressions.greaterThan("tip_amount", 10))
                .build()) {
            long count = filtered.spliterator().getExactSizeIfKnown();
            System.out.println("Filtered count: " + count);
        }

    }
}
