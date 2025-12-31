package com.Karthi175.accounts.service.impl;


import com.Karthi175.accounts.dto.AccountsDto;
import com.Karthi175.accounts.dto.CardsDto;
import com.Karthi175.accounts.dto.CustomerDetailsDto;
import com.Karthi175.accounts.dto.LoansDto;
import com.Karthi175.accounts.entity.Accounts;
import com.Karthi175.accounts.entity.Customer;
import com.Karthi175.accounts.exception.ResourceNotFoundException;
import com.Karthi175.accounts.mapper.AccountsMapper;
import com.Karthi175.accounts.mapper.CustomerMapper;
import com.Karthi175.accounts.repository.AccountsRepository;
import com.Karthi175.accounts.repository.CustomerRepository;
import com.Karthi175.accounts.service.ICustomersService;
import com.Karthi175.accounts.service.client.CardsFeignClient;
import com.Karthi175.accounts.service.client.LoansFeignClient;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomersServiceImpl implements ICustomersService {

    private AccountsRepository accountsRepository;
    private CustomerRepository customerRepository;
    private CardsFeignClient cardsFeignClient;
    private LoansFeignClient loansFeignClient;

    /**
     * @param mobileNumber - Input Mobile Number
     * @return Customer Details based on a given mobileNumber
     */
    @Override
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber) {
        Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber)
        );
        Accounts accounts = accountsRepository.findByCustomerId(customer.getCustomerId()).orElseThrow(
                () -> new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString())
        );

        CustomerDetailsDto customerDetailsDto = CustomerMapper.mapToCustomerDetailsDto(customer, new CustomerDetailsDto());
        customerDetailsDto.setAccountsDto(AccountsMapper.mapToAccountsDto(accounts, new AccountsDto()));

        ResponseEntity<LoansDto> loansDtoResponseEntity = loansFeignClient.fetchLoanDetails(mobileNumber);
        customerDetailsDto.setLoansDto(loansDtoResponseEntity.getBody());

        ResponseEntity<CardsDto> cardsDtoResponseEntity = cardsFeignClient.fetchCardDetails(mobileNumber);
        customerDetailsDto.setCardsDto(cardsDtoResponseEntity.getBody());

        return customerDetailsDto;

    }
}