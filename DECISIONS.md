# Engineering Decisions



## Assumptions

- Pricing API 5xx responses and connection problems are considered temporary failures. 
- Pricing API 4xx responses are considered failures that need attention. 
- Retrying pricing manually is enough for the scope of this challenge. 
- The existing in-memory repository is enough for the exercise.

## Important decisions and trade-offs

- An order is saved before trying to obtain its price. This gives the order a stable ID even when the Pricing API is
  unavailable. 
- Orders start as PENDING_PRICING. 
- If pricing succeeds, the same order becomes CONFIRMED. 
- If a temporary pricing failure happens, the order stays PENDING_PRICING and can be retried. 
- For a non-temporary pricing failure, the order moves to NEEDS_ATTENTION. 
- I chose an explicit retry action instead of automatic background retries to keep the solution small and easy to understand.

## Pricing API observations that influenced the design

- The Pricing API is an external dependency and can be unavailable while an order is being created.
Because of this, accepting an order and successfully pricing an order are treated as separate steps. A successful
request to the Order Service does not necessarily mean that the order is already confirmed.

## Browser UI and operational feedback

- How does the HTML/CSS screen communicate pricing state and recovery behavior?

  R: The screen shows the current status of each order using the states CONFIRMED, PENDING_PRICING, and NEEDS_ATTENTION.
  It also shows whether the unit price and total price are available. Pending orders display Not priced and include a
  Retry pricing button, so the user can try pricing the same order again after the provider becomes available.


- What information did you deliberately expose or hide from a store/support user?

  R: I exposed the order status, stable order ID, product information, market, quantity, price information, and the
  retry action because these are useful for understanding the current state of the order. I did not expose technical exception details or internal integration errors in the table because they are not necessary
for a store user and could make the screen harder to understand.

## Known limitations

- Orders are stored only in memory and are lost when the application restarts. 
- Pricing retries are manual. 
- There is no retry limit or retry delay. Failure classification is intentionally simple.

## What I would change for production

- For a production system, I would use persistent database storage so accepted orders survive application restarts.

## AI-assisted work and validation

- I used an AI assistant during the implementation to help me understand parts of the existing project, discuss implementation options, and help with code changes.
- I also used AI assistance when setting up and using Docker because I had not worked with Docker before this challenge.

