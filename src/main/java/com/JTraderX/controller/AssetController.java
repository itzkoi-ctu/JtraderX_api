package com.JTraderX.controller;


import com.JTraderX.model.Asset;
import com.JTraderX.model.User;
import com.JTraderX.response.ApiResponse;
import com.JTraderX.services.asset.AssetService;
import com.JTraderX.services.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    private final UserService userService;

    @GetMapping("/{assetId}/asset")
    public ResponseEntity<Asset> getAssetById(@PathVariable Long assetId) throws Exception{
        Asset asset = assetService.getAssetById(assetId);
        return ResponseEntity.ok().body(asset);
    }

    @GetMapping("/coin/{coinId}/user")
    public ResponseEntity<ApiResponse> getAssetByUserIdAndCoinId(@PathVariable String coinId,
                                                           @RequestHeader("Authorization") String jwt) throws Exception{
        User user = userService.findUserProfileByJwt(jwt);
        Asset asset = assetService.findAssetByUserIdAndCoinId(user.getId(), coinId);

        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(),"Get asset by userId and coinId", asset));
    }

    @GetMapping("/user")
    public ResponseEntity<List<Asset>> getAssetsForUser(@RequestHeader("Authorization") String jwt) throws Exception{
        User user = userService.findUserProfileByJwt(jwt);
        List<Asset> assets = assetService.getUsersAssets(user.getId());

        return ResponseEntity.ok().body(assets);
    }

}
