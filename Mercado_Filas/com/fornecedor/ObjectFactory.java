
package com.fornecedor;

import javax.xml.bind.annotation.XmlRegistry;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the com.fornecedor package. 
 * <p>An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {


    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: com.fornecedor
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link PagarProdutosResponse }
     * 
     */
    public PagarProdutosResponse createPagarProdutosResponse() {
        return new PagarProdutosResponse();
    }

    /**
     * Create an instance of {@link ComprarProdutosRequest }
     * 
     */
    public ComprarProdutosRequest createComprarProdutosRequest() {
        return new ComprarProdutosRequest();
    }

    /**
     * Create an instance of {@link ComprarProdutosResponse }
     * 
     */
    public ComprarProdutosResponse createComprarProdutosResponse() {
        return new ComprarProdutosResponse();
    }

    /**
     * Create an instance of {@link PagarProdutosRequest }
     * 
     */
    public PagarProdutosRequest createPagarProdutosRequest() {
        return new PagarProdutosRequest();
    }

}
