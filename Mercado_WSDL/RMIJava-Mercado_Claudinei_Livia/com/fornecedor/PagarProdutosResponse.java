
package com.fornecedor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for anonymous complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType>
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="confirmacao" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "confirmacao"
})
@XmlRootElement(name = "pagarProdutosResponse")
public class PagarProdutosResponse {

    protected boolean confirmacao;

    /**
     * Gets the value of the confirmacao property.
     * 
     */
    public boolean isConfirmacao() {
        return confirmacao;
    }

    /**
     * Sets the value of the confirmacao property.
     * 
     */
    public void setConfirmacao(boolean value) {
        this.confirmacao = value;
    }

}
