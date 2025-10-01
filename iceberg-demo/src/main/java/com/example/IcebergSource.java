package com.example;

import java.util.Collection;

import org.apache.iceberg.catalog.Catalog;
import org.apache.iceberg.catalog.TableIdentifier;
import org.apache.iceberg.data.IcebergGenerics;
import org.apache.iceberg.data.IcebergGenerics.ScanBuilder;
import org.apache.iceberg.expressions.Expression;
import org.apache.iceberg.Table;

public class IcebergSource {

    private Catalog catalog;
    //e.g. taxi_dataset
    private String icebergTableName;
    //e.g. default
    private String icebergTableFolderBase;

    //TODO must be in ordered list

    private Expression whereExpression;
    private Collection<String> columns;

    public static IcebergSource create(Catalog catalog, String icebergTableName, String IcebergTableFolderBase) {
        IcebergSource icebergSource = new IcebergSource(catalog, icebergTableName, IcebergTableFolderBase, null, null);
        return icebergSource;
    }

    public static IcebergSource create(Catalog catalog, String icebergTableName, String IcebergTableFolderBase, Expression whereExpression) {
        IcebergSource icebergSource = new IcebergSource(catalog, icebergTableName, IcebergTableFolderBase, whereExpression, null);
        return icebergSource;
    }

    public static IcebergSource create(Catalog catalog, String icebergTableName, String IcebergTableFolderBase, Collection<String> columns ) {
        IcebergSource icebergSource = new IcebergSource(catalog, icebergTableName, IcebergTableFolderBase, null, columns);
        return icebergSource;
    }

    public static IcebergSource create(Catalog catalog, String icebergTableName, String IcebergTableFolderBase, Expression whereExpression, Collection<String> columns ) {
        IcebergSource icebergSource = new IcebergSource(catalog, icebergTableName, IcebergTableFolderBase, whereExpression, columns);
        return icebergSource;
    }


    
    private IcebergSource(Catalog catalog, String icebergTableName, String IcebergTableFolderBase, Expression whereExpression, Collection<String> columns) {
        this.catalog = catalog;
        this.icebergTableName = icebergTableName;
        this.icebergTableFolderBase = IcebergTableFolderBase;

        this.whereExpression = whereExpression;
        this.columns = columns;
    }

    public Catalog getCatalog() {
        return catalog;
    }

    public String getIcebergTableName() {
        return icebergTableName;
    }

    public String getIcebergTableFolderBase() {
        return icebergTableFolderBase;
    }

    public Expression getWhereExpression() {
        return whereExpression;
    }

    public Collection<String> getColumns() {
        return columns;
    }

    private void extractNumberOfRows() {
        getScanBuilder().build().spliterator().getExactSizeIfKnown();
        
    }

    private org.apache.iceberg.Table getTable() {
        TableIdentifier tableId = TableIdentifier.of(getIcebergTableFolderBase(), getIcebergTableName());
        return this.catalog.loadTable(tableId);
    }

    private ScanBuilder getScanBuilder() {
        ScanBuilder scanBuilder = IcebergGenerics.read(getTable());
        if (this.whereExpression != null) {
            scanBuilder = scanBuilder.where(this.whereExpression);
        }
        return scanBuilder;
    }
    
}
