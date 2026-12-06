public interface PriceService {
    // Returned when the card can't be found.
    double NOT_FOUND = -1;
    
    // return the Near Mint market price in USD, or NOT_FOUND.
    double fetchMarketPrice(Card card) throws PriceLookupException;
}
